# PropOdds

Monte Carlo simulator that estimates your odds of passing a prop-firm trading evaluation.

## The Problem

I trade futures on prop-firm evaluation accounts, where you have to reach a profit target before hitting a trailing drawdown. Your chances of successfully passing an evaluation depends on your average win, average loss, w/l % and the account's rules, and that is difficult to calculate in a real-world probabilistic way. I want to know my actual odds before paying for an evaluation.


## How It Works
 
PropOdds runs 10,000 simulated evaluations and counts how they end:
 
- **Inputs:** win rate, average win, average loss and trades per day (typed in, or pulled from a CSV trade log), plus the account's profit target and trailing drawdown.
- **Each trade** wins or loses at random, weighted by your win rate.
- **Each evaluation** ends when the balance reaches the profit target (passed), hits the drawdown floor (failed), or 30 trading days go by (timed out). The floor trails to your highest end-of-day balance.
- **Results:** the percentage of evaluations that passed, failed and timed out, plus the median number of days it took to pass. An optional seed makes a run repeatable (good for comparing the results of different stats).

![System diagram](System_Diagram.png)


Matrix: [Eisenhower_Matrix.pdf](Eisenhower_Matrix.pdf)

## Tech Stack

- **Language:** Java
- **Libraries:** Java standard library only (`java.util.Random` for the simulation, `BufferedReader` and `FileReader` for reading trade logs)
- **External tools:** none needed to run. Git to clone the repo.
- **Data storage:** nothing is saved. Inputs come from the command line or a CSV trade log (`sample_trades.csv` is included), and results print to the terminal.

## Setup

1. **Install a JDK (17 or newer)** if you don't already have one.
2. **Clone the repo and compile:**
```bash
git clone https://github.com/PNades/prop-odds
cd prop-odds
javac src/PropOdds.java
```
3. **Run it** from the `prop-odds` folder:
```bash
java -cp src PropOdds 0.45 300 200 3 3000 2000 42
```
  
## Usage
 
```bash
java -cp src PropOdds <winRate> <avgWin> <avgLoss> <tradesPerDay> <profitTarget> <drawdown> [seed]
```

| Argument | Meaning | Example |
|---|---|---|
| `winRate` | Fraction of trades that win (0 to 1) | `0.45` |
| `avgWin` | Average dollars made on a winning trade | `300` |
| `avgLoss` | Average dollars lost on a losing trade (positive number) | `200` |
| `tradesPerDay` | Trades taken per day | `3` |
| `profitTarget` | Profit needed to pass the evaluation | `3000` |
| `drawdown` | Trailing drawdown measured from the highest end-of-day balance | `2000` |
| `seed` | Optional. Repeats the exact same results every run | `42` |
 
Example (with seed `42`, you get exactly this output):
 
```
$ java -cp src PropOdds 0.45 300 200 3 3000 2000 42
Win rate 45% | Avg win $300 | Avg loss $200 | 3 trades/day
Target $3,000 | Drawdown $2,000 | 30-day limit
Simulated 10,000 evaluations (seed 42)
------------------------------
Passed                   48.3%
Failed                   30.4%
Timed out                21.3%
------------------------------
Median days to pass    17 days
```
 
Without a seed, results vary slightly between runs.

### Using a trade log
 
Instead of typing your stats, you can point PropOdds at a CSV of your past trades. It calculates the win rate, average win, average loss and trades per day for you:
 
```bash
java -cp src PropOdds <tradeLog.csv> <profitTarget> <drawdown> [seed]
```
 
The file needs a header row, then one completed trade per row, in date order, with no blank lines. The layout is the same as Tradovate's Performance report.
 
```
date,symbol,side,qty,entryPrice,exitPrice,pnl
2026-11-02,NQZ6,Short,1,21498.00,21509.25,-225.00
2026-11-03,NQZ6,Short,1,21372.50,21358.75,275.00
```
 
Only `date` (to count trading days) and `pnl` are used in the calculation. Trades with a P&L of 0 are skipped. The repo includes [sample_trades.csv](sample_trades.csv), with 45 NQ trades:
 
```
$ java -cp src PropOdds sample_trades.csv 3000 2000 42
Read 45 trades over 15 days from sample_trades.csv
Win rate 49% | Avg win $305 | Avg loss $209 | 3 trades/day
Target $3,000 | Drawdown $2,000 | 30-day limit
Simulated 10,000 evaluations (seed 42)
------------------------------
Passed                   70.0%
Failed                   16.5%
Timed out                13.5%
------------------------------
Median days to pass    16 days
```

## Roadmap
 
- [x] Set up the repo, README, Eisenhower Matrix and system diagram
- [x] Parse and validate the 6 command-line arguments
- [x] Simulate one day of trades
- [x] Simulate a full evaluation with a profit target and end-of-day trailing drawdown
- [x] Run 10,000 evaluations and report pass, fail and timeout percentages
- [x] Calculate the median days to pass and format the results table
- [x] Add an optional seed and README usage examples
- [x] Read stats from a CSV trade log *(Schedule feature)*
- [ ] Daily loss limit and consistency rules
- [ ] Presets for common account types
- [ ] Save results to CSV

## Demo

[Video Walkthrough](https://drive.google.com/file/d/1JaoRtushDa_RAiCBduFt99xzml0Sj9Pq/view?usp=sharing)

## Author

Prem Nadesan ([@PNades](https://github.com/PNades))
