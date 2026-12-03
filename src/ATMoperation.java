import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Implementation of Methods/Operation in ATM system
public class ATMoperation {
    // Data Fields
    private static String userID;
    private static double balance;
    private static final double USD_KH_EXCHANG_RATE = 4000;
    private static String currencySymbol = "៛";
    private static int transactionCount=0;
    private static String lastType="";
    private static double lastPreviousBalance=0;
    private static double lastAmount=0;
    private static double lastBalance=0;
    private static String lastSymbol="";
    private static String lastDate="";
    private static String lastTime="";
    private String lastTransactionID;


    // Used for Switching Mode Between KHR and USD (Give the default currency to KHR)
    private static boolean isKHR = true;

    // set the active user balance (after login successfully)
    public void setBalance(double userBalance){
        balance = userBalance;
    }
    
    // set userID (after login successfully)
    public void setUserID(String userid){
        userID = userid;
    }


    public void showBalance(){
        System.out.printf(Styling.GREEN + Styling.BOLD + "\n\nCurrent Balance: %s%,.2f\n\n"  + Styling.RESET,  currencySymbol, toDisplayCurrency(balance));
    }
    
    public void deposit(double amount) throws IOException{

        if (!(amount > 0)){
            System.out.println(Styling.YELLOW + "\nInvalid amount. The amount must be greater than 0.\n" + Styling.RESET);
            return;
        }

        double previous=toDisplayCurrency(balance);
        double amountInKHR = toBaseKHR(amount);
        balance += amountInKHR;

        CsvHandler.saveBalanceToCSV("../db/balance_info.csv", "userBalance", userID, balance);

        saveLastTransaction(userID, "DEPOSIT", amount, previous);
        // Just Remind the Balance to the user
        System.out.printf(Styling.GREEN + Styling.BOLD + "\n\nDeposit Successfully\nCurrent Balance: %s%,.2f\n\n" + Styling.RESET, currencySymbol, toDisplayCurrency(balance));
    }
    public void withdraw(double amount)  throws IOException{

        if (!(amount > 0)){
            System.out.println(Styling.YELLOW + "\nInvalid amount. The amount must be greater than 0.\n" + Styling.RESET);
            return;
        }

        double amountInKHR = toBaseKHR(amount);

        if (amountInKHR <= balance){
            double previous=toDisplayCurrency(balance);
            balance -= amountInKHR;


            CsvHandler.saveBalanceToCSV("../db/balance_info.csv", "userBalance", userID, balance);

            saveLastTransaction(userID, "WITHDRAW", amount, previous);
             // Just Remind the Balance to the user
            System.out.printf(Styling.GREEN + Styling.BOLD + "\n\nWithdraw Successfully\nCurrent Balance:  %s%,.2f\n\n" + Styling.RESET, currencySymbol, toDisplayCurrency(balance));
        }
        else{
            System.out.println(Styling.RED +Styling.BOLD + "Warning: Cannot Withdraw" + Styling.RESET);
            System.out.printf(Styling.RED +Styling.BOLD +"%s%,.2f is exceed your balance : %s%,.2f\n\n\n" + Styling.RESET, currencySymbol, amount, currencySymbol, toDisplayCurrency(balance));
        }
    }

    public void switchToKHR(){
        // Exchange to USD only if the currency is NOT KHR (Dolloar)
        if (!isKHR){
            //balance = balance * USD_KH_EXCHANG_RATE;
            
            // set to KHR mode
            isKHR = true;
            // set currency symbol back to KHR
            currencySymbol = "៛";

            // Just Tell user that it Successfully switch to KHR
            System.out.printf(Styling.GREEN +Styling.BOLD +"\n\nSuccessfully Switch to KHR \n\n\n" + Styling.RESET);
        }else{
            System.out.println(Styling.YELLOW + "\n\nStill In KHR Mode\n\n" + Styling.RESET);
        }
    }
    public void switchToUSD(){
        // Exchange to USD only if the currency is KHR
        if (isKHR){
            // balance = balance / USD_KH_EXCHANG_RATE;

            // set to NON KHR Mode (USD Mode)
            isKHR = false;
            // set currency symbol back to dollar
            currencySymbol = "$";

            // Just Tell user that it Successfully switch to KHR
            System.out.printf(Styling.GREEN +Styling.BOLD +"\n\nSuccessfully Switch to USD \n\n\n" + Styling.RESET);

        } else{
            System.out.println(Styling.YELLOW + "\n\nStill In USD Mode\n\n" + Styling.RESET);
        }
    }


    // Converts stored KHR -> current display currency (for printing)
    private static double toDisplayCurrency(double amountInKHR) {
        return isKHR ? amountInKHR : amountInKHR / USD_KH_EXCHANG_RATE;
    }

    // Converts user input -> KHR (for storing/math)
    private static double toBaseKHR(double inputAmount) {
        return isKHR ? inputAmount : inputAmount * USD_KH_EXCHANG_RATE;
    }

    // it remembers the most recent transaction deposit and withdraw

    private void saveLastTransaction(String userID, String type, double amount, double previousBalance) {
        String csvPath = "../db/transaction.csv";

        try {
            // 1. Generate the ID from the CSV file so it never resets on program restart
            String txID = CsvHandler.generateNextTransactionID(csvPath);

            // 2. Save to memory for printReceipt()
            transactionCount++;
            lastTransactionID = txID;
            lastType = type;
            lastPreviousBalance = previousBalance;
            lastAmount = amount;
            lastBalance = toDisplayCurrency(balance);
            lastSymbol = currencySymbol;
            lastDate = LocalDate.now().toString();
            lastTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

            // 3. Save the exact same transaction + txID to transaction.csv
            CsvHandler.saveTransactionToCSV(
                    csvPath,
                    txID,
                    userID,
                    type,
                    previousBalance,
                    amount,
                    toDisplayCurrency(balance),
                    currencySymbol
            );
        } catch (IOException e) {
            System.err.println("Failed to save transaction to CSV: " + e.getMessage());
        }
    }


    //print receipt for recent transaction
    public void printReceipt(String userID) throws IOException{
        String accName = CsvHandler.getEntry("../db/user_info.csv", "userName", userID);
        String accID=userID;
        String maskedAccount="****" + accID.substring(accID.length()-4);

        if (transactionCount==0){
            System.out.println(Styling.YELLOW+"\nNo transaction to print a receipt for.\n"+Styling.RESET);
            return;
        }
        // currency name from the symbol saved with the transaction
        String currencyName;
        if (lastSymbol == "$"){
            currencyName = "USD";
        } else {
            currencyName = "KHR";
        }

        System.out.println();
        System.out.println("========================================");
        System.out.println("            ATM BANK RECEIPT");
        System.out.println("========================================");
        System.out.println("Account Name   : " + accName);
        System.out.println("Account Number : " + maskedAccount);
        System.out.println("----------------------------------------");
        System.out.println("Transaction    : " + lastType);
        System.out.println("Currency       : " + currencyName);
        System.out.println("----------------------------------------");
        System.out.printf("Previous       : %s%,.2f\n", lastSymbol, lastPreviousBalance);
        System.out.printf("Amount         : %s%,.2f\n", lastSymbol, lastAmount);
        System.out.printf("New Balance    : %s%,.2f\n", lastSymbol, lastBalance);
        System.out.println("----------------------------------------");
        System.out.println("Date           : " + lastDate);
        System.out.println("Time           : " + lastTime);
        System.out.printf("Transaction ID : %s\n", lastTransactionID);
        System.out.println("========================================");
        System.out.println("Thanks for using our ATM Services!");
        System.out.println("========================================");
        System.out.println();
    }


    // view all transactions history of active user (query by userID)
    public void viewTransactionHistory(String userID) {
        try {
            String[][] history = CsvHandler.getTransactionsByUserID("../db/transaction.csv", userID);

            if (history.length == 0) {
                System.out.println(Styling.YELLOW+"\n\nNo transactions found for User ID: " + userID + "\n\n"+Styling.RESET);
                return;
            }

            System.out.println("\n==========================================================================================");
            System.out.printf("%-10s %-10s %-14s %-14s %-14s %-12s %-10s%n",
                    "TxID", "Type", "Prev Bal", "Amount", "New Bal", "Date", "Time");
            System.out.println("==========================================================================================");

            for (int i = 0; i < history.length; i++) {
                String[] row = history[i];
                // Columns: [0]=transactionID, [1]=userID, [2]=type, [3]=prevBal, [4]=amount, [5]=newBal, [6]=currency, [7]=date, [8]=time
                System.out.printf("%-10s %-10s %-14s %-14s %-14s %-12s %-10s%n",
                        row[0],
                        row[2],
                        row[3] + " " + row[6],
                        row[4] + " " + row[6],
                        row[5] + " " + row[6],
                        row[7],
                        row[8]
                );
            }
            System.out.println("==========================================================================================\n");
        } catch (IOException e) {
            System.err.println("Error reading transaction history: " + e.getMessage());
        }
    }

}
