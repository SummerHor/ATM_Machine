# ATM_Machine




#### Mini Data Base (CSV)

1. user_info.csv
2. user_balance.csv
3. transaction.csv


#### Changes Made from the previous version
1. Add a new feature, the user who is running the program can display all his/her transaction history.
2. Move the data stored in array in java file into csv file as a small database.
3. To deal with CSV file, the `CsvHandler class` was created:

    - `readColumn(String filePath, String columnName)` : mainly for authentication step. This method can read a specific column in Csv file and load/store them in Array.

    - `getEntry(String filePath, String columnName, String userID)` and `getEntryDouble()` : used for reading a specific entry in the csv file querrying by `filename`, `columnName`, `userID`.  (This 2 methods share the same purpose. The main difference is the data type they read.)

    - `saveBalanceToCSV()` : Update the Balance of user when they deposit or withdraw money successfully (query by userID)
    - `generateNextTransactionID(String filepath)` : Generate Next transaction ID (Look through the csv file `transaction.csv`, then count the number of rows. The next transaction ID is number of rows + 1)

    - `saveTransactionToCSV()` : Save the transaction into CSV file, `transaction.csv`. (This method append the last transaction to the last row of csv file `transaction.csv` without overwriting the existing rows).

    - `getTransactionsByUserID(String filepath, String userID)` : get the a specfic user's transactions, querying by its userID and store them in 2D array.


4. Exception and Error-Handling:
    
    - `readMenuOption(Scanner scanner)` : Handling Type Error when reading/scanning the user input while selecting the option in Menu Option.
    - `readAmount(Scanner scanner)` :  Safely reading the number. Returns NaN (after printing a message) if the input is not a valid number.
