import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

public class PropOdds {
	private static final int MAX_DAYS = 30;
	private static final int RUNS = 10000;
	private static final String CORRECTION = 
		"Usage: java -cp src PropOdds <winRate> <avgWin> <avgLoss> <tradesPerDay> <profitTarget> <drawdown> [seed]\n"
		+ "   or: java -cp src PropOdds <tradeLog.csv> <profitTarget> <drawdown> [seed]\n"
		+ "Example: java -cp src PropOdds 0.45 300 200 3 3000 2000 42\n"
		+ "Example: java -cp src PropOdds sample_trades.csv 3000 2000 42";

	// print example command if user puts in the wrong number of arguments or none
	public static void main(String[] args) {
		// a trade log replaces the first 4 arguments, so it needs 3 required arguments instead of 6
		int required = 6;
		if (args.length > 0 && args[0].endsWith(".csv")) {
			required = 3;
		}

		// need the required arguments plus an optional seed at the end
		if (args.length != required && args.length != required + 1) {
			System.out.println(CORRECTION);
			return;
		}
	
		double winRate;
		double avgWin;
		double avgLoss;
		int tradesPerDay;
		double profitTarget;
		double drawdown;
		int seed = 0;
		boolean useSeed = false;
		
		// assign values to variables and make sure they are all ints, doubles
		try {
			if (required == 3) {
				// get win rate, average win, average loss and trades per day from the trade log
				double[] stats = readTradeLog(args[0]);
				if (stats == null) {
					return;
				}
				winRate = stats[0];
				avgWin = stats[1];
				avgLoss = stats[2];
				tradesPerDay = (int) stats[3];
			} else {
				winRate = Double.parseDouble(args[0]);
				avgWin = Double.parseDouble(args[1]);
				avgLoss = Double.parseDouble(args[2]);
				tradesPerDay = Integer.parseInt(args[3]);
			}
			profitTarget = Double.parseDouble(args[required - 2]);
			drawdown = Double.parseDouble(args[required - 1]);

			// optional last argument (random seed)
			if (args.length == required + 1) {
				seed = Integer.parseInt(args[required]);
				useSeed = true;
			}
		} catch (NumberFormatException e) {
			System.out.println("Error: every argument must be a number (tradesPerDay and seed must be whole numbers).");
			System.out.println(CORRECTION);
			return;
		}

		if (winRate <= 0 || winRate >= 1) {
            System.out.println("Error: winRate must be between 0 and 1.");
            return;
        }
        if (avgWin <= 0 || avgLoss <= 0 || tradesPerDay <= 0 || profitTarget <= 0 || drawdown <= 0) {
            System.out.println("Error: avgWin, avgLoss, tradesPerDay, profitTarget and drawdown must be positive.");
            return;
        }
		
		// seed makes the random sequence repeat exactly, so the same command gives the same results
		Random rng;
		if (useSeed) {
			rng = new Random(seed);
		} else {
			rng = new Random();
		}
		int passes = 0;
		int fails = 0;
		int timeouts = 0;
		int[] passesOnDay = new int[MAX_DAYS + 1];

		// reset values between each run and count how run each ends
		for (int run = 0;  run < RUNS; run++) {
			double balance = 0;
			double peak = 0;
			double floor = -drawdown;
			String outcome = "TIMED OUT";
			boolean finished = false;
			int day = 0;
		

			// trade until the account passes, fails, or times out
			while (!finished && day < MAX_DAYS) {
				day++;

				// randomly assign wins and losses weighted by the winrate, and stop
				// and stop trading if the account passes, fails
				for (int trade = 1; trade <= tradesPerDay && !finished; trade++) {
					if (rng.nextDouble() < winRate) {
						balance += avgWin;
					} else {
						balance -= avgLoss;
					}

					if (balance >= profitTarget) {
						outcome = "PASSED";
						finished = true;
					} else if (balance <= floor) {
						outcome = "FAILED";
						finished = true;
					}
				}

				// drawdown floor moves up after a new high EOD balance
				if (balance > peak) {
					peak = balance;
					floor = peak - drawdown;
				}
			}

			if (outcome.equals("PASSED")) {
				passes++;
				passesOnDay[day]++;
			} else if (outcome.equals("FAILED")) {
				fails++;
			} else {
				timeouts++;
			}
		}
		
		// go through the days in order and add passes until half are counted
		String median = "N/A";
		if (passes > 0) {
			int counted = 0;
			for (int i = 1; i <= MAX_DAYS; i++) {
				counted += passesOnDay[i];
				if (counted * 2 >= passes) {
					median = i + " days";
					break;
				}
			}
		}

		// print the inputs and results as a table
		System.out.printf("Win rate %.0f%% | Avg win $%,.0f | Avg loss $%,.0f | %d trades/day%n",
			winRate * 100, avgWin, avgLoss, tradesPerDay);
		System.out.printf("Target $%,.0f | Drawdown $%,.0f | %d-day limit%n",
			profitTarget, drawdown, MAX_DAYS);
		if (useSeed) {
			System.out.printf("Simulated %,d evaluations (seed %d)%n", RUNS, seed);
		} else {
			System.out.printf("Simulated %,d evaluations%n", RUNS);
		}
		System.out.println("------------------------------");
		System.out.printf("%-20s%9.1f%%%n", "Passed", passes * 100.0 / RUNS);
		System.out.printf("%-20s%9.1f%%%n", "Failed", fails * 100.0 / RUNS);
		System.out.printf("%-20s%9.1f%%%n", "Timed out", timeouts * 100.0 / RUNS);
		System.out.println("------------------------------");
		System.out.printf("%-20s%10s%n", "Median days to pass", median);
	}

	// reads a trade log CSV with one trade per row
	// date,symbol,side,qty,entryPrice,exitPrice,pnl
	// returns {winRate, avgWin, avgLoss, tradesPerDay} or null if the file can't be used
	private static double[] readTradeLog(String fileName) {
		int wins = 0;
		int losses = 0;
		double totalWon = 0;
		double totalLost = 0;
		int days = 0;
		String lastDate = "";
		int lineNumber = 1;

		try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
			reader.readLine();
			String line;
			while ((line = reader.readLine()) != null) {
				lineNumber++;
				String[] columns = line.split(",");
				if (columns.length != 7) {
					System.out.println("Error: line " + lineNumber + " of " + fileName + " should have 7 columns.");
					return null;
				}

				// trades are in date order so new date means a new trading day
				String date = columns[0];
				if (!date.equals(lastDate)) {
					days++;
					lastDate = date;
				}

				// pnl is the last column, positive is a win, negative is a loss, 0 is skipped
				double pnl = Double.parseDouble(columns[6]);
				if (pnl > 0) {
					wins++;
					totalWon += pnl;
				} else if (pnl < 0) {
					losses++;
					totalLost -= pnl;
				}
			}
		} catch (IOException e) {
			System.out.println("Error: couldn't read " + fileName);
			return null;
		} catch (NumberFormatException e) {
			System.out.println("Error: pnl on line " + lineNumber + " of " + fileName + " isn't a number.");
			return null;
		}

		if (wins == 0 || losses == 0) {
			System.out.println("Error: the trade log needs at least one winning and one losing trade.");
			return null;
		}

		int trades = wins + losses;
		System.out.printf("Read %d trades over %d days from %s%n", trades, days, fileName);
		double winRate = (double) wins / trades;
		double avgWin = totalWon / wins;
		double avgLoss = totalLost / losses;
		double tradesPerDay = Math.max(1, Math.round((double) trades / days));
		return new double[] {winRate, avgWin, avgLoss, tradesPerDay};
	}
}