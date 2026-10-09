import java.util.Scanner;
//import java.security.MessageDigest;
public class Main{

    public static void main(String[] args) throws Exception{

        // ATM Operation Object and Methods
        ATMoperation operation = new ATMoperation();

        boolean EXIT = false;
        boolean successfulLogin;
        // Initialize Scanner Object
        Scanner scanner = new Scanner(System.in);
        
        // userIndex is used to access any information of that user.
        int userIndex = Authentication.login(User.userIDArr, User.userPasswordArr);
        
        if (userIndex >= 0){
            successfulLogin = true;

        } else{
            successfulLogin = false;
        }

        if (successfulLogin){

            // set the user balance to ATM operation
            operation.setBalance(User.userBalanceArr[userIndex]);
            System.out.println(Styling.GREEN + "\nLogin Successfully\n" + Styling.RESET);
            System.out.println("------- Welcome To ATM System-------\n");
        } else{
            System.out.println(Styling.RED + "Failed to Login!!\n" + Styling.RESET);
        }
        
        // The Entry where the ATM system run (only after login successfully)
        while (successfulLogin && !EXIT){

            System.out.println("Choose the following option: ");
            System.out.println("     1. -- Show Current Balance --");
            System.out.println("     2. -- Deposit Money --");
            System.out.println("     3. -- Withdraw Money --");
            System.out.println("     4. -- Display In KHR (៛) --");
            System.out.println("     5. -- Display In USD ($) --");
            System.out.println("     6. -- Print Receipt --");
            System.out.println("     7. -- EXIT the system --");
            System.out.print(">> ");
            int option = scanner.nextInt();
            // use to break the loop
            if (EXIT){
                break;
            }


            switch(option){
                // Case 1 : Show balance
                case 1:
                    operation.showBalance();
                    break;

                // Case 2: Deposit
                case 2:
                   System.out.println("Enter the Amount of Money to Deposit");
                   System.out.print(">> ");
                   double amountToDeposit = scanner.nextDouble();
                   operation.deposit(amountToDeposit);

                   break;
                
                // Case 3 : Withdraw
                case 3:
                   System.out.println("Enter the Amount of Money to Withdraw");
                   System.out.print(">> ");
                   double amountToWithdraw = scanner.nextDouble();
                   operation.withdraw(amountToWithdraw);

                   break;

                // Case 4: Switch Currency to KHR 
                case 4:
                    operation.switchToKHR();
                   break;
                
                // Case 5 : Switch Currency to USD
                case 5: 
                    operation.switchToUSD();
                   break;

                // Case 6 : Print receipt of the last transaction
                case 6:
                    operation.printReceipt(userIndex);
                    break;

                // Case 7 : EXIT the System
                case 7:
                    EXIT = true;
                    System.out.println(Styling.GREEN + "\nExiting the System ...." + Styling.RESET);
                    System.out.println(Styling.GREEN+ "Thanks for using our ATM Services 🙏🙏🙏" + Styling.RESET);
                    break;

                default:
                    System.out.println(Styling.YELLOW + Styling.BOLD + "\nInvalid Option. Please Select Between 1 to 7\n\n\n" + Styling.RESET);
            }


        }
        scanner.close();

    }
}
