// Users Information are stored in arrays, and can be accesed through index 
// (so that's why login() return the user's index to identify which user is login successfully)
// set userIndex to -1 (for fail to login / NO user)
public class User{
    public static String userNameArr[] = {"Jonathan", "Vattey", "Adam SONG", "Maliz", "Sophavatey", "Lika"};
    public static String userIDArr[] = {"12345678", "22222222", "00000000", "00000001", "00000007", "00000008"};
    public static String userPasswordArr[] ={
        "49c583abd863611adf52722ed9a8808200aada60cde3db478fe3137c0e67435e6574d03fbab1b7f5a9e3f5303eb91f5b01f092fe1decd7c863588b10e9a9964c",
        "8c8813980af74745d3f2387ff300e2a65a0d346a7a012c78621090663b5ea91832827c2870643256bc42d4ef158de1ad1b4c9a2d47735958d5bb7f194ed1dd48",
        "ce9bb522040a117184dcb960a43ea69b5b32abeed0a3f16558827316b3b4c9ef2f23753ee3b8165c9e4fb8bb6d6e49cb8e09cac6d36a94c11eaeece5ccd5339d",
        "11a7d4fbdc4109f2b4a1360a2feef4b3e870503cc4ca06ea2aa5bca244d6541959d32671971d6cf670110838db17109fe04253c62cab53d83d39a52952decf2a",
        "8acb3d84a8547c4b2a9f951f95eab023d2a3cd5eb4d16c79de6b226ea048cd44aa8ecb9915514f7f862b4409adacf5d19c81dce4bf794b5e1a3281b275f641c1",
        "389be072d2291778320cf02e7bdef9688b6c564b5d024e2ea773f46c7cef1f7f9c288569973fafe7d4b80aa9a7b270c73e5fc1ce94b23ca9757a0fc7b0b799c0"
    };
    
    public static String userSaltArr[] = {
            ";:&%!}/{_5)1080}6^'/",
            "'8:3;4]!=4||}{]-,=9$`",
            "=2:$7{?#2)]>0|#.[[;),",
            ";8:]~'286>^@`.$31>-#4",
            "62:27}]],'919~%,`=]}$",
            "05:^4;`{{={3_9-'$>=|\\"
    };

    public static double userBalanceArr[] = {1000000, 5000000, 400000, 20260000, 12000000, 1500000, 900000};
}
