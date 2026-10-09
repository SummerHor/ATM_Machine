import java.util.Scanner;
public class Authentication{

    // authentication/Login (Multiple Users)
    public static int login(String userIDArr[], String userPasswordArr[]){
        // Init the Scanner Object
        Scanner scanner = new Scanner(System.in);

        int attemptAllowed = 3;
        // set userIndex = -1 as the default, means no user login OR user fails to login
        int userIndex = -1;
        while (attemptAllowed > 0){
            System.out.print("Enter your user ID: ");
            String inputID = scanner.next();
            System.out.print("\nEnter your Password: ");
            String inputPassword = scanner.next();
            for (int index = 0; index < userIDArr.length; index ++){
                if (inputID.equals(userIDArr[index])){
                    if (inputPassword.equals(userPasswordArr[index])){
                        userIndex = index;
                        return userIndex;
                    }
                } 
            }
            
            // usernames or paswords are NOT found in the arrays
            attemptAllowed --;
            System.out.printf(Styling.YELLOW + "\nYou have %d attempt(s) left\n\n\n" + Styling.RESET, attemptAllowed);
        }

        scanner.close();
        return userIndex;
    }

    // NEXT task
    // Implementing Hashing Password Process (use SHA256, add salt), and embedded it to login().
}
