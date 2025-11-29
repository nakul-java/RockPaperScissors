import java.util.Random;
import java.util.Scanner;

public class RockPaperScissors {
    enum Move { ROCK, PAPER, SCISSORS }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random rand = new Random();

        System.out.println("=== Rock Paper Scissors ===");
        boolean playAgain = true;

        while (playAgain) {
            int roundsToWin = askBestOfRounds(sc);
            int neededToWin = (roundsToWin / 2) + 1;
            int userScore = 0;
            int compScore = 0;
            int round = 1;

            while (userScore < neededToWin && compScore < neededToWin) {
                System.out.printf("%nRound %d - Make your move (rock/r, paper/p, scissors/s): ", round);
                Move userMove = readUserMove(sc);
                Move compMove = Move.values()[rand.nextInt(3)];

                System.out.printf("You chose: %s | Computer chose: %s%n", userMove, compMove);

                int result = determineRoundWinner(userMove, compMove);
                if (result > 0) {
                    userScore++;
                    System.out.println("You win this round!");
                } else if (result < 0) {
                    compScore++;
                    System.out.println("Computer wins this round.");
                } else {
                    System.out.println("This round is a tie.");
                }

                System.out.printf("Score -> You: %d | Computer: %d%n", userScore, compScore);
                round++;
            }

            if (userScore > compScore) {
                System.out.println("\n*** Congratulations — you won the match! ***");
            } else {
                System.out.println("\n*** Computer won the match. Better luck next time! ***");
            }

            System.out.print("\nPlay again? (y/n): ");
            playAgain = readYesNo(sc);
            System.out.println();
        }

        System.out.println("Thanks for playing! Goodbye.");
        sc.close();
    }

    // Ask and validate a best-of rounds (must be positive odd integer)
    private static int askBestOfRounds(Scanner sc) {
        while (true) {
            System.out.print("Enter number of rounds (best of - must be an odd number, e.g. 3,5,7): ");
            String line = sc.nextLine().trim();
            try {
                int rounds = Integer.parseInt(line);
                if (rounds > 0 && rounds % 2 == 1) return rounds;
                System.out.println("Please enter a positive odd number.");
            } catch (NumberFormatException e) {
                System.out.println("That's not a valid number. Try again.");
            }
        }
    }

    // Read user's move and validate (accepts rock/r, paper/p, scissors/s - case-insensitive)
    private static Move readUserMove(Scanner sc) {
        while (true) {
            String input = sc.nextLine().trim().toLowerCase();
            switch (input) {
                case "rock":
                case "r":
                    return Move.ROCK;
                case "paper":
                case "p":
                    return Move.PAPER;
                case "scissors":
                case "scissor":  // accept small typo
                case "s":
                    return Move.SCISSORS;
                default:
                    System.out.print("Invalid move. Please type rock/r, paper/p, or scissors/s: ");
            }
        }
    }

    // Determine winner: return +1 if user wins, -1 if computer wins, 0 for tie
    private static int determineRoundWinner(Move user, Move comp) {
        if (user == comp) return 0;
        switch (user) {
            case ROCK:
                return (comp == Move.SCISSORS) ? 1 : -1;
            case PAPER:
                return (comp == Move.ROCK) ? 1 : -1;
            case SCISSORS:
                return (comp == Move.PAPER) ? 1 : -1;
            default:
                return 0;
        }
    }

    // Read yes/no response from user
    private static boolean readYesNo(Scanner sc) {
        while (true) {
            String ans = sc.nextLine().trim().toLowerCase();
            if (ans.equals("y") || ans.equals("yes")) return true;
            if (ans.equals("n") || ans.equals("no")) return false;
            System.out.print("Please answer y (yes) or n (no): ");
        }
    }
}
