import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection{

    private static final String url = "jdbc:postgresql://localhost:5432/fitness_club_db";
    private static final String user = "postgres";
    private static final String password = "Tejko2006";

    //every operation uses this to connect to the database
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(url, user, password);
    }
}



