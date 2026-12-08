import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class TrainerOperations{

    //log in with an email, returns the trainer_id or -1 if no trainer has that email
    public int login(String email){
        String SQL = "SELECT trainer_id, first_name, last_name FROM trainer WHERE email=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()){
                System.out.println("Welcome " + rs.getString("first_name") + " " + rs.getString("last_name") + "!");
                return rs.getInt("trainer_id");
            }
            System.out.println("No trainer has the email " + email);

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
        return -1;
    }

    //print the trainer's availability
    public void printAvailability(int trainerId){
        String SQL = "SELECT * FROM trainer_availability WHERE trainer_id=? ORDER BY start_time";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setInt(1, trainerId);
            ResultSet rs = pstmt.executeQuery();
            while(rs.next()){
                System.out.println(rs.getTimestamp("start_time") + " to " + rs.getTimestamp("end_time"));
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //add a time when the trainer is available, it cant overlap with one they already have
    public void addAvailability(int trainerId, Timestamp start, Timestamp end){
        String checkSQL = "SELECT COUNT(*) FROM trainer_availability WHERE trainer_id=? AND start_time < ? AND ? < end_time";
        String insertSQL = "INSERT INTO trainer_availability(trainer_id,start_time,end_time) VALUES(?,?,?)";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement check = conn.prepareStatement(checkSQL); PreparedStatement insert = conn.prepareStatement(insertSQL)){
            check.setInt(1, trainerId);
            check.setTimestamp(2, end);
            check.setTimestamp(3, start);
            ResultSet rs = check.executeQuery();
            rs.next();
            if(rs.getInt(1) > 0){
                System.out.println("This time overlaps with availability you already have.");
                return;
            }
            insert.setInt(1, trainerId);
            insert.setTimestamp(2, start);
            insert.setTimestamp(3, end);
            insert.executeUpdate();
            System.out.println("Availability added!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //print the classes the trainer is teaching using the class_schedule view
    public void printSchedule(int trainerId){
        String SQL = "SELECT * FROM class_schedule WHERE trainer_id=? ORDER BY start_time";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            pstmt.setInt(1, trainerId);
            ResultSet rs = pstmt.executeQuery();
            while(rs.next()){
                System.out.println(rs.getString("class_name") + " | " + rs.getString("room_name") + " | " + rs.getTimestamp("start_time") + " to " + rs.getTimestamp("end_time")
                    + " | " + rs.getInt("registered") + "/" + rs.getInt("capacity") + " registered");
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }
}

