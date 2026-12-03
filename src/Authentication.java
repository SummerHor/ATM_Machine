import java.util.Scanner;
import java.security.MessageDigest;
import java.util.HexFormat;
public class Authentication{

    // Implementing Hashing Password Process (use SHA512, add salt), and then embedded it to login().
    // salt is implemented to prevent rainbow attack
    // salt (20 characters length) (first half is added to the front of the password, and second half is added the end of end of pasword)

    // Throws Exception is needed, otherwise, the MessageDigest does NOT even allow us to compile
    public static String hashingProcess(String password, String salt, String algorithm) throws Exception{
        // Initializing MessageDigest Instance / Object
        MessageDigest messageDigest = MessageDigest.getInstance(algorithm);

        // splitting salt into 2 part
        String firstHalfSalt = salt.substring(0, 10);
        String secondHalfSalt = salt.substring(10, 20);

        // Adding salt to password
        String passwordWithSalt = firstHalfSalt + password +  secondHalfSalt;

        // convert raw passwordWithSalt into Byte (because messageDigest take input as byte)
        byte[] passwordWithSalt_BYTE = passwordWithSalt.getBytes();

        // Give passwordWithSalt to get digest 
        messageDigest.update(passwordWithSalt_BYTE);

        // Run hashing function (digest)
        byte[] digestedPasswordWithSalt_BYTE = messageDigest.digest();

        // Convert the digested/hashed Password from byte to hexadecimal format
        String hashPasswordWithSalt = HexFormat.of().formatHex(digestedPasswordWithSalt_BYTE);

        return hashPasswordWithSalt;

    }

    // authentication/Login (Multiple Users)
    public static String login(String userIDArr[], String userPasswordArr[]) throws Exception{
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
                    // get User's Salt
                    String userSalt = CsvHandler.getEntry("../db/user_info.csv", "userSalt", userIDArr[index]);
                    // inputPassword is going to our hashingProcess() (set algorithm = "SHA-512")
                    String inputPasswordHash = hashingProcess(inputPassword, userSalt, "SHA-512");
                    if (inputPasswordHash.equals(userPasswordArr[index])){
                        userIndex = index;
                        return userIDArr[userIndex];
                    }
                } 
            }
            
            // usernames or paswords are NOT found in the arrays
            attemptAllowed --;
            System.out.printf(Styling.YELLOW + "\nYou have %d attempt(s) left\n\n\n" + Styling.RESET, attemptAllowed);
        }

        scanner.close();
        return "";
    }

    // Generate Random Integer for accessing the character in characters
     
    public static int generateInt(int min, int max){
        return (int) ((max - min + 1) * Math.random() + min);
    }
    // Gennerate a Random 20-character Salt for each user 
    public static String generateSalt(int length){
        String characters = "!#$%&'()*+-./:;<=>?@[]^_{|}~0123456789abcdefghijklmnopqrstuvwxyz"; // 38 + 26 = 64 characters
        String salt = "";
        // loop "length" times
        for (int i = 1; i <= length; i++){
            int randomIndex = generateInt(0, 63);
            salt += characters.charAt(randomIndex);
        }

        return salt;
        //return characters;
    }


}
