package ui;
import dao.*;
import model.User;
import java.util.*;
public class GroomerMenu {
 private final User user;private final Scanner in;private final ActivityLogDao logs;private final PetGroomingDao dao;
 public GroomerMenu(User u,Scanner s,ActivityLogDao l,PetGroomingDao d){user=u;in=s;logs=l;dao=d;}
 public void show(){boolean run=true;while(run){
  System.out.println("\n=== GROOMER MENU ===\n1 View my assigned appointments\n2 Update grooming progress\n3 View all appointment details assigned to me\n4 Logout");
  switch(readInt("Choose: ")){
   case 1,3->{List<String> a=dao.assignedAppointments(user.username());if(a.isEmpty())System.out.println("No appointments assigned to you.");else a.forEach(System.out::println);}
   case 2->update();case 4->{logs.log(user.id(),user.username(),"LOGOUT","Groomer logged out");run=false;}default->System.out.println("Invalid choice.");
  }
 }}
 private void update(){dao.assignedAppointments(user.username()).forEach(System.out::println);int id=readInt("Appointment ID: ");System.out.println("1 SCHEDULED  2 IN_PROGRESS  3 COMPLETED");int c=readInt("New status: ");String status=switch(c){case 1->"SCHEDULED";case 2->"IN_PROGRESS";case 3->"COMPLETED";default->null;};if(status==null){System.out.println("Invalid status.");return;}String notes=read("Service notes: ");if(dao.updateAppointmentStatus(id,status,notes,user.username())){logs.log(user.id(),user.username(),"GROOMING_STATUS_UPDATED","Appointment "+id+" set to "+status);System.out.println("Appointment updated.");}else System.out.println("Update failed. Check appointment ID.");}
 private String read(String p){System.out.print(p);return in.nextLine().trim();}
 private int readInt(String p){while(true){try{return Integer.parseInt(read(p));}catch(Exception e){System.out.println("Enter a valid number.");}}}
}
