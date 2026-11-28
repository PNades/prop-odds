import java.util.Random;

public class PropOdds {
	private static final int MAX_DAYS = 30;
	private static final int RUNS = 10000;
	private static final String CORRECTION = 
		"Usage: java -cp src PropOdds <	<winRate> <avgWin> <avgLoss> <tradesPerDay> <profitTarget> <drawdown>\n"
		+ "Example: java -cp src PropOdds 0.45 300 200 3 3000 2000";

	// print example command if user puts in the wrong number of arguments or none
	public static void main(String[] args) {
		if (args.length != 6) {
			System.out.println(CORRECTION);
			return;
		}
	
		double winRate;
		double avgWin;
		double avgLoss;
		int tradesPerDay;
		double profitTarget;
		double drawdown;
		
		// assign values to variables and make sure they are all ints, doubles
		try {
			winRate = Double.parseDouble(args[0]);
			avgWin = Double.parseDouble(args[1]);
			avgLoss = Double.parseDouble(args[2]);
			tradesPerDay = Integer.parseInt(args[3]);
			profitTarget = Double.parseDouble(args[4]);
			drawdown = Double.parseDouble(args[5]);
		} catch (NumberFormatException e) {
			System.out.println("Error: every argument must be a number (tradesPerDay must be a whole number).");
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
		
		Random rng = new Random();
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

				// trailing drawdown: move the floor up after a new high EOD balance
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
		String median = "";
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
		System.out.printf("Simulated %,d evaluations%n", RUNS);
		System.out.println("------------------------------");
		System.out.printf("%-20s%9.1f%%%n", "Passed", passes * 100.0 / RUNS);
		System.out.printf("%-20s%9.1f%%%n", "Failed", fails * 100.0 / RUNS);
		System.out.printf("%-20s%9.1f%%%n", "Timed out", timeouts * 100.0 / RUNS);
		System.out.println("------------------------------");
		System.out.printf("%-20s%10s%n", "Median days to pass", median);
	}
}
