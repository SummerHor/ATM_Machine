// Implementation of Methods/Operation in ATM system
public class ATMoperation{
    // Data Fields
    private static double balance;
    private static double USD_KH_EXCHANG_RATE = 4000;
    private static char currencySymbol = '៛';

    // Used for Switching Mode Between KHR and USD (Give the default currency to KHR)
    private static boolean isKHR = true;

    // set the active user balance (after login successfully)
    public void setBalance(double userBalance){
        balance = userBalance;
    }


    public void showBalance(){
        System.out.println(Styling.GREEN + Styling.BOLD + "\n\nCurrent Balance: " + currencySymbol + balance + "\n\n" + Styling.RESET);
    }
    
    public void deposit(double amount){
        balance += amount;


        // Just Remind the Balance to the user
        System.out.println(Styling.GREEN + Styling.BOLD + "\n\nDeposit Successfully\nCurrent Balance: " + currencySymbol + balance + "\n\n" + Styling.RESET);
    }
    public void withdraw(double amount){
        if (amount <= balance){
            balance -= amount;

             // Just Remind the Balance to the user
            System.out.println(Styling.GREEN + Styling.BOLD + "\n\nWithdraw Successfully\nCurrent Balance: " + currencySymbol + balance + "\n\n" + Styling.RESET);
        }
        else{
            System.out.println(Styling.RED +Styling.BOLD + "Warning: Cannot Withdraw" + Styling.RESET);
            System.out.printf(Styling.RED +Styling.BOLD +"%.3f is exceed your balance : %.3f\n\n\n" + Styling.RESET, amount, balance);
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
            System.out.printf(Styling.GREEN +Styling.BOLD +"Successfully Switch to KHR \n\n\n" + Styling.RESET);
        }else{
            System.out.println("Still In KHR Mode");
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
            System.out.printf(Styling.GREEN +Styling.BOLD +"Successfully Switch to USD \n\n\n" + Styling.RESET);

        } else{
            System.out.println("Still In USD Mode");
        }
    }
}
