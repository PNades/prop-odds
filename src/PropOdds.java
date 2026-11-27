import java.util.Random;
public class PropOdds {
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
		double dayPnl = 0;

		// randomly assign wins and losses weighted by the winrate, print individual trade results and add to the pnl
		for (int trade = 1; trade <= tradesPerDay; trade++) {
			if (rng.nextDouble() < winRate) {
				dayPnl += avgWin;
				System.out.println("Trade " + trade + ": WIN +$" + avgWin);
			} else {
				dayPnl -= avgLoss;
				System.out.println("Trade " + trade + ": LOSS -$" + avgLoss);
			}
		}

		System.out.println("Day P&L: $" + dayPnl);
	}
}
