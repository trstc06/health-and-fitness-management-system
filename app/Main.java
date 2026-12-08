import java.sql.Date;
import java.sql.Timestamp;
import java.util.Scanner;

public class Main{

    static Scanner scanner = new Scanner(System.in);
    static MemberOperations memberOps = new MemberOperations();
    static TrainerOperations trainerOps = new TrainerOperations();
    static AdminOperations adminOps = new AdminOperations();

    public static void main(String[] args){
        while(true){
            System.out.println("\nHealth and Fitness Club");
            System.out.println("1. Member login");
            System.out.println("2. Register as a new member");
            System.out.println("3. Trainer login");
            System.out.println("4. Admin");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");

            if(choice == 1){
                int memberId = memberOps.login(readLine("Email: "));
                if(memberId != -1){
                    memberMenu(memberId);
                }
            }else if(choice == 2){
                String firstName = readLine("First name: ");
                String lastName = readLine("Last name: ");
                String email = readLine("Email: ");
                Date dateOfBirth = readDate("Date of birth (YYYY-MM-DD): ");
                String gender = readLine("Gender (Male, Female or Other): ");
                String phone = readLine("Phone: ");
                int memberId = memberOps.registerMember(firstName, lastName, email, dateOfBirth, gender, phone);
                if(memberId != -1){
                    memberMenu(memberId);
                }
            }else if(choice == 3){
                int trainerId = trainerOps.login(readLine("Email: "));
                if(trainerId != -1){
                    trainerMenu(trainerId);
                }
            }else if(choice == 4){
                adminMenu();
            }else if(choice == 0){
                break;
            }
        }
        scanner.close();
    }

    //member menu
    static void memberMenu(int memberId){
        while(true){
            System.out.println("\nMember Menu");
            System.out.println("1. Update my profile");
            System.out.println("2. Set my goal weight");
            System.out.println("3. Log health metrics");
            System.out.println("4. Health history");
            System.out.println("5. Register for a group class");
            System.out.println("0. Logout");
            int choice = readInt("Choose: ");

            if(choice == 1){
                memberOps.printProfile(memberId);
                String firstName = readLine("New first name: ");
                String lastName = readLine("New last name: ");
                String email = readLine("New email: ");
                String phone = readLine("New phone: ");
                memberOps.updateProfile(memberId, firstName, lastName, email, phone);
            }else if(choice == 2){
                memberOps.printProfile(memberId);
                memberOps.setGoalWeight(memberId, readDouble("Goal weight (kg): "));
            }else if(choice == 3){
                double weight = readDouble("Weight (kg): ");
                double height = readDouble("Height (cm): ");
                int heartRate = readInt("Heart rate (bpm): ");
                memberOps.logMetric(memberId, weight, height, heartRate);
            }else if(choice == 4){
                memberOps.printHealthHistory(memberId);
            }else if(choice == 5){
                memberOps.printUpcomingClasses();
                memberOps.registerForClass(memberId, readInt("Class id: "));
            }else if(choice == 0){
                return;
            }
        }
    }

    //trainer menu
    static void trainerMenu(int trainerId){
        while(true){
            System.out.println("\nTrainer Menu");
            System.out.println("1. Set availability");
            System.out.println("2. My schedule");
            System.out.println("0. Logout");
            int choice = readInt("Choose: ");

            if(choice == 1){
                trainerOps.printAvailability(trainerId);
                Timestamp start = readTimestamp("From (YYYY-MM-DD HH:MM): ");
                Timestamp end = readTimestamp("To (YYYY-MM-DD HH:MM): ");
                trainerOps.addAvailability(trainerId, start, end);
            }else if(choice == 2){
                trainerOps.printSchedule(trainerId);
            }else if(choice == 0){
                return;
            }
        }
    }

    //admin menu
    static void adminMenu(){
        while(true){
            System.out.println("\nAdmin Menu");
            System.out.println("1. Create a class");
            System.out.println("2. Change a class time");
            System.out.println("3. Assign a room to a class");
            System.out.println("0. Back");
            int choice = readInt("Choose: ");

            if(choice == 1){
                adminOps.printRooms();
                String name = readLine("Class name: ");
                int trainerId = readInt("Trainer id: ");
                int roomId = readInt("Room id: ");
                Timestamp start = readTimestamp("Start (YYYY-MM-DD HH:MM): ");
                Timestamp end = readTimestamp("End (YYYY-MM-DD HH:MM): ");
                int capacity = readInt("Capacity: ");
                adminOps.createClass(name, trainerId, roomId, start, end, capacity);
            }else if(choice == 2){
                adminOps.printClasses();
                int classId = readInt("Class id: ");
                Timestamp start = readTimestamp("New start (YYYY-MM-DD HH:MM): ");
                Timestamp end = readTimestamp("New end (YYYY-MM-DD HH:MM): ");
                adminOps.updateClassTime(classId, start, end);
            }else if(choice == 3){
                adminOps.printClasses();
                adminOps.printRooms();
                int classId = readInt("Class id: ");
                adminOps.assignRoom(classId, readInt("Room id: "));
            }else if(choice == 0){
                return;
            }
        }
    }

    static String readLine(String prompt){
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    //keeps asking until a whole number is typed
    static int readInt(String prompt){
        while(true){
            try{
                return Integer.parseInt(readLine(prompt));
            }catch(NumberFormatException ex){
                System.out.println("Enter a whole number.");
            }
        }
    }

    static double readDouble(String prompt){
        while(true){
            try{
                return Double.parseDouble(readLine(prompt));
            }catch(NumberFormatException ex){
                System.out.println("Enter a number.");
            }
        }
    }

    static Date readDate(String prompt){
        while(true){
            try{
                return Date.valueOf(readLine(prompt));
            }catch(IllegalArgumentException ex){
                System.out.println("Enter the date like 2027-01-15");
            }
        }
    }

    //":00" is added for the seconds
    static Timestamp readTimestamp(String prompt){
        while(true){
            try{
                return Timestamp.valueOf(readLine(prompt) + ":00");
            }catch(IllegalArgumentException ex){
                System.out.println("Enter the time like 2027-01-15 14:30");
            }
        }
    }
}


