package util;

public class SetupTest {
    public static void main(String[] args) {
        DBInitializer.initialize();
        DBConnection.closeConnection();
        System.out.println("✅ SetupTest finished.");
    }
}