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
        
        // Read userID and userPassword column in user_info.csv and store them into array
        String userIDArr[] = CsvHandler.readColumn("../db/user_info.csv", "userID");
        String userPasswordArr[] = CsvHandler.readColumn("../db/user_info.csv", "userPassword");

        // userID is used to access any information of that user. (userID act as the primary key in user_info.csv and foreign key for other 2 files)
        String userID = Authentication.login(userIDArr, userPasswordArr);
        
        if (!userID.equals("")){
            successfulLogin = true;

        } else{
            successfulLogin = false;
        }

        if (successfulLogin){

            // Read balance Entry from userBalance column in balance_info.csv and store them into array
            double balance = CsvHandler.getDoubleEntry("../db/balance_info.csv", "userBalance", userID); 
            // set the user balance and userID to ATM operation
            operation.setBalance(balance);
            operation.setUserID(userID);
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
            System.out.println("     6. -- Print Last Transaction Receipt --");
            System.out.println("     7. -- View Transaction History --");
            System.out.println("     8. -- EXIT the system --");
            System.out.print(">> ");
            //int option = scanner.nextInt();
            int option = readMenuOption(scanner);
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
//                   System.out.println("Enter the Amount of Money to Deposit");
//                   System.out.print(">> ");
//                   double amountToDeposit = scanner.nextDouble();
//                   operation.deposit(amountToDeposit);
//
//                   break;
                    System.out.println("Enter the Amount of Money to Deposit");
                    double amountToDeposit = readAmount(scanner);
                    if (!Double.isNaN(amountToDeposit)){
                        operation.deposit(amountToDeposit);
                    }
                    break;
                
                // Case 3 : Withdraw
                case 3:
//                   System.out.println("Enter the Amount of Money to Withdraw");
//                   System.out.print(">> ");
//                   double amountToWithdraw = scanner.nextDouble();
//                   operation.withdraw(amountToWithdraw);
//
//                   break;
                    System.out.println("Enter the Amount of Money to Withdraw");
                    double amountToWithdraw = readAmount(scanner);
                    if (!Double.isNaN(amountToWithdraw)){
                        operation.withdraw(amountToWithdraw);
                    }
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
                    operation.printReceipt(userID);
                    break;
                
                case 7:
                    operation.viewTransactionHistory(userID);
                    break;

                // Case 8 : EXIT the System
                case 8:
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

    public static int readMenuOption(Scanner scanner){
        if (!scanner.hasNextLine()){
            return 8;
        }
        String text = scanner.nextLine().trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e){
            return -1;
        }
    }

    // Returns NaN (after printing a message) if the input is not a valid number.
    public static double readAmount(Scanner scanner){
        System.out.print(">> ");
        if (!scanner.hasNextLine()){
            return Double.NaN;
        }
        String text = scanner.nextLine().trim();
        try {
            double amount = Double.parseDouble(text);
            if (Double.isNaN(amount)){
                throw new NumberFormatException("NaN is not an amount");
            }
            return amount;
        } catch (NumberFormatException e){
            System.out.println(Styling.YELLOW + "\nInvalid amount. Please enter numbers only (example: 25.50)\n" + Styling.RESET);
            return Double.NaN;
        }
    }
}


