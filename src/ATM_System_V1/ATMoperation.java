import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Implementation of Methods/Operation in ATM system
public class ATMoperation{
    // Data Fields
    private static double balance;
    private static double USD_KH_EXCHANG_RATE = 4000;
    private static char currencySymbol = '៛';
    private static int transactionCount=0;
    private static String lastType="";
    private static double lastPreviousBalance=0;
    private static double lastAmount=0;
    private static double lastBalance=0;
    private static char lastSymbol=' ';
    private static String lastDate="";
    private static String lastTime="";


    // Used for Switching Mode Between KHR and USD (Give the default currency to KHR)
    private static boolean isKHR = true;

    // set the active user balance (after login successfully)
    public void setBalance(double userBalance){
        balance = userBalance;
    }


    public void showBalance(){
        System.out.printf(Styling.GREEN + Styling.BOLD + "\n\nCurrent Balance: %c%,.2f\n\n"  + Styling.RESET,  currencySymbol, balance);
    }
    
    public void deposit(double amount){
        double previous=balance;
        balance += amount;
        saveLastTransaction("DEPOSIT", amount, previous);


        // Just Remind the Balance to the user
        System.out.printf(Styling.GREEN + Styling.BOLD + "\n\nDeposit Successfully\nCurrent Balance: %c%,.2f\n\n" + Styling.RESET, currencySymbol, balance);
    }
    public void withdraw(double amount){
        if (amount <= balance){
            double previous=balance;
            balance -= amount;
            saveLastTransaction("WITHDRAW", amount, previous);
             // Just Remind the Balance to the user
            System.out.printf(Styling.GREEN + Styling.BOLD + "\n\nWithdraw Successfully\nCurrent Balance:  %c%,.2f\n\n" + Styling.RESET, currencySymbol, balance);
        }
        else{
            System.out.println(Styling.RED +Styling.BOLD + "Warning: Cannot Withdraw" + Styling.RESET);
            System.out.printf(Styling.RED +Styling.BOLD +"%c%,.2f is exceed your balance : %c%,.2f\n\n\n" + Styling.RESET, currencySymbol, amount, currencySymbol, balance);
        }
    }

    public void switchToKHR(){
        // Exchange to USD only if the currency is NOT KHR (Dolloar)
        if (!isKHR){
            balance = balance * USD_KH_EXCHANG_RATE;
            
            // set to KHR mode
            isKHR = true;
            // set currency symbol back to KHR
            currencySymbol = '៛';

            // Just Tell user that it Successfully switch to KHR
            System.out.printf(Styling.GREEN +Styling.BOLD +"\n\nSuccessfully Switch to KHR \n\n\n" + Styling.RESET);
        }else{
            System.out.println(Styling.YELLOW + "\n\nStill In KHR Mode\n\n" + Styling.RESET);
        }
    }
    public void switchToUSD(){
        // Exchange to USD only if the currency is KHR
        if (isKHR){
            balance = balance / USD_KH_EXCHANG_RATE;

            // set to NON KHR Mode (USD Mode)
            isKHR = false;
            // set currency symbol back to dollar
            currencySymbol = '$';

            // Just Tell user that it Successfully switch to KHR
            System.out.printf(Styling.GREEN +Styling.BOLD +"\n\nSuccessfully Switch to USD \n\n\n" + Styling.RESET);

        } else{
            System.out.println(Styling.YELLOW + "\n\nStill In USD Mode\n\n" + Styling.RESET);
        }
    }

    // it remembers the most recent transaction deposit and withdraw
    private void saveLastTransaction(String type, double amount, double previousBalance){
        transactionCount++;
        lastType=type;
        lastPreviousBalance=previousBalance;
        lastAmount=amount;
        lastBalance=balance;
        lastSymbol=currencySymbol;
        lastDate= LocalDate.now().toString();
        lastTime= LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    //print receipt for recent transaction
    public void printReceipt(int userIndex){
        String accName = User.userNameArr[userIndex];
        String accID=User.userIDArr[userIndex];
        String maskedAccount="****" + accID.substring(accID.length()-4);

        if (transactionCount==0){
            System.out.println(Styling.YELLOW+"\nNo transaction to print a receipt for.\n"+Styling.RESET);
            return;
        }
        // currency name from the symbol saved with the transaction
        String currencyName;
        if (lastSymbol == '$'){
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
        System.out.printf("Previous       : %c%,.2f\n", lastSymbol, lastPreviousBalance);
        System.out.printf("Amount         : %c%,.2f\n", lastSymbol, lastAmount);
        System.out.printf("New Balance    : %c%,.2f\n", lastSymbol, lastBalance);
        System.out.println("----------------------------------------");
        System.out.println("Date           : " + lastDate);
        System.out.println("Time           : " + lastTime);
        System.out.printf("Transaction ID : %06d\n", transactionCount);
        System.out.println("========================================");
        System.out.println("Thanks for using our ATM Services!");
        System.out.println("========================================");
        System.out.println();
    }

}
