# PropOdds

Monte Carlo simulator that estimates your odds of passing a prop-firm trading evaluation.

## The Problem

I trade futures on prop-firm evaluation accounts, where you have to reach a profit target before hitting a trailing drawdown. Your chances of successfully passing an evaluation depends on your average win, average loss, w/l % and the account's rules, and that is difficult to calculate in a real-world probabilistic way. I want to know my actual odds before paying for an evaluation.

## MVP Scope

- Read win rate, average win, average loss, trades per day, profit target and drawdown from the command line
- Simulate trading paths trade by trade with random wins and losses
- Stop each path at the profit target (pass), the end-of-day trailing drawdown (failed) or 30 days (timeout)
- Run 10,000 paths and print pass%, fail%, timeout% and median days to pass


![System diagram](System_Diagram.png)


Matrix: [Eisenhower_Matrix.pdf](Eisenhower_Matrix.pdf)

## Tech Stack

- **Language:** Java
- **Libraries:** Java standard library only (`Random`, `Arrays`)
- **Data:** none stored. The inputs come from the command line, and results print to the terminal

## Setup
 
```bash
git clone https://github.com/PNades/prop-odds
cd prop-odds
javac src/PropOdds.java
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
 
Without a seed, results vary slightly from run to run.

## Future Plans

- [ ] Daily loss limit and consistency rules
- [ ] Presets for common account types
- [ ] Read stats from a trade log CSV
- [ ] Save results to CSV

## Author

Prem Nadesan
