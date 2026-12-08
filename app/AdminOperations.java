import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class AdminOperations{

    //print all the rooms
    public void printRooms(){
        String SQL = "SELECT * FROM room ORDER BY room_id";
        try(Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(SQL)){
            while(rs.next()){
                System.out.println(rs.getInt("room_id") + " | " + rs.getString("room_name") + " | fits " + rs.getInt("capacity"));
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //print every class using the class_schedule view
    public void printClasses(){
        String SQL = "SELECT * FROM class_schedule ORDER BY start_time";
        try(Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(SQL)){
            while(rs.next()){
                System.out.println(rs.getInt("class_id") + " | " + rs.getString("class_name") + " | " + rs.getString("first_name") + " " + rs.getString("last_name")
                + " | " + rs.getString("room_name") + " | " + rs.getTimestamp("start_time") + " to " + rs.getTimestamp("end_time") + " | " + rs.getInt("capacity") + " spots");
            }

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //create a new class
    public void createClass(String className, int trainerId, int roomId, Timestamp start, Timestamp end, int capacity){
        String SQL = "INSERT INTO group_class(class_name,trainer_id,room_id,start_time,end_time,capacity) VALUES(?,?,?,?,?,?)";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(SQL)){
            if(!classIsOk(conn, trainerId, roomId, start, end, capacity, 0)){
                return;
            }
            pstmt.setString(1, className);
            pstmt.setInt(2, trainerId);
            pstmt.setInt(3, roomId);
            pstmt.setTimestamp(4, start);
            pstmt.setTimestamp(5, end);
            pstmt.setInt(6, capacity);
            pstmt.executeUpdate();
            System.out.println("Class created!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //move a class to a new time
    public void updateClassTime(int classId, Timestamp start, Timestamp end){
        String findSQL = "SELECT * FROM group_class WHERE class_id=?";
        String updateSQL = "UPDATE group_class SET start_time=?, end_time=? WHERE class_id=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement find = conn.prepareStatement(findSQL); PreparedStatement update = conn.prepareStatement(updateSQL)){
            find.setInt(1, classId);
            ResultSet rs = find.executeQuery();
            if(!rs.next()){
                System.out.println("There is no class with the id " + classId);
                return;
            }
            if(!classIsOk(conn, rs.getInt("trainer_id"), rs.getInt("room_id"), start, end, rs.getInt("capacity"), classId)){
                return;
            }
            update.setTimestamp(1, start);
            update.setTimestamp(2, end);
            update.setInt(3, classId);
            update.executeUpdate();
            System.out.println("Class updated!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //assign a different room to a class
    public void assignRoom(int classId, int roomId){
        String findSQL = "SELECT * FROM group_class WHERE class_id=?";
        String updateSQL = "UPDATE group_class SET room_id=? WHERE class_id=?";
        try(Connection conn = DBConnection.getConnection(); PreparedStatement find = conn.prepareStatement(findSQL); PreparedStatement update = conn.prepareStatement(updateSQL)){
            find.setInt(1, classId);
            ResultSet rs = find.executeQuery();
            if(!rs.next()){
                System.out.println("There is no class with the id " + classId);
                return;
            }
            if(!roomIsOk(conn, roomId, rs.getTimestamp("start_time"), rs.getTimestamp("end_time"), rs.getInt("capacity"), classId)){
                return;
            }
            update.setInt(1, roomId);
            update.setInt(2, classId);
            update.executeUpdate();
            System.out.println("Room assigned!");

        }catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    //checks before creating or moving a class
    //classId is the class being changed so it doesnt conflict with itself (0 for a new class)
    private boolean classIsOk(Connection conn, int trainerId, int roomId, Timestamp start, Timestamp end, int capacity, int classId) throws SQLException{
        String availableSQL = "SELECT COUNT(*) FROM trainer_availability WHERE trainer_id=? AND start_time<=? AND end_time>=?";
        String busySQL = "SELECT COUNT(*) FROM group_class WHERE trainer_id=? AND class_id<>? AND start_time < ? AND ? < end_time";
        try(PreparedStatement available = conn.prepareStatement(availableSQL); PreparedStatement busy = conn.prepareStatement(busySQL)){
            available.setInt(1, trainerId);
            available.setTimestamp(2, start);
            available.setTimestamp(3, end);
            ResultSet rs = available.executeQuery();
            rs.next();
            if(rs.getInt(1) == 0){
                System.out.println("The trainer is not available at that time.");
                return false;
            }

            busy.setInt(1, trainerId);
            busy.setInt(2, classId);
            busy.setTimestamp(3, end);
            busy.setTimestamp(4, start);
            ResultSet rs2 = busy.executeQuery();
            rs2.next();
            if(rs2.getInt(1) > 0){
                System.out.println("The trainer already has a class at that time.");
                return false;
            }
        }
        return roomIsOk(conn, roomId, start, end, capacity, classId);
    }

    //checks that the room exists, is big enough and isnt booked at that time
    private boolean roomIsOk(Connection conn, int roomId, Timestamp start, Timestamp end, int capacity, int classId) throws SQLException{
        String roomSQL = "SELECT capacity FROM room WHERE room_id=?";
        String bookedSQL = "SELECT COUNT(*) FROM group_class WHERE room_id=? AND class_id<>? AND start_time < ? AND ? < end_time";
        try(PreparedStatement room = conn.prepareStatement(roomSQL); PreparedStatement booked = conn.prepareStatement(bookedSQL)){
            room.setInt(1, roomId);
            ResultSet rs = room.executeQuery();
            if(!rs.next()){
                System.out.println("There is no room with the id " + roomId);
                return false;
            }
            if(capacity > rs.getInt("capacity")){
                System.out.println("The room only fits " + rs.getInt("capacity") + " people.");
                return false;
            }

            booked.setInt(1, roomId);
            booked.setInt(2, classId);
            booked.setTimestamp(3, end);
            booked.setTimestamp(4, start);
            ResultSet rs2 = booked.executeQuery();
            rs2.next();
            if(rs2.getInt(1) > 0){
                System.out.println("That room is already booked at that time.");
                return false;
            }
        }
        return true;
    }
}

