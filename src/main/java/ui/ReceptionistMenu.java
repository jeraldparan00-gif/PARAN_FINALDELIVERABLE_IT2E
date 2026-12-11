package ui;
import dao.*;
import model.User;
import java.util.*;
public class ReceptionistMenu {
 private final User user; private final Scanner in; private final ActivityLogDao logs; private final PetGroomingDao dao;
 public ReceptionistMenu(User u,Scanner s,ActivityLogDao l,PetGroomingDao d){user=u;in=s;logs=l;dao=d;}
 public void show(){boolean run=true;while(run){
  System.out.println("\n=== RECEPTIONIST / CASHIER ===\n1 Register client\n2 Register pet\n3 View/search appointments\n4 Schedule appointment\n5 Update appointment\n6 Cancel appointment\n7 View client history\n8 Process payment / receipt\n9 View payment records\n10 Edit client\n11 Edit pet\n12 Deactivate client\n13 Logout");
  switch(readInt("Choose: ")){
   case 1->addClient();case 2->addPet();case 3->showList(dao.appointments(read("Search date/client/pet (blank=all): ")));
   case 4->schedule();case 5->edit();case 6->cancel();case 7->history();case 8->payment();case 9->showList(dao.paymentHistory());case 10->editClient();case 11->editPet();case 12->deactivate();case 13->{logs.log(user.id(),user.username(),"LOGOUT","Receptionist logged out");run=false;}
   default->System.out.println("Invalid choice.");
  }
 }}
 private void addClient(){String n=read("Client full name: ");if(n.isBlank()){System.out.println("Name required.");return;}boolean ok=dao.addClient(n,read("Contact number: "),read("Email: "),read("Address: "));done(ok,"CLIENT_REGISTERED","Client: "+n);}
 private void addPet(){showList(dao.clients());int id=readInt("Client ID: ");String n=read("Pet name: ");int age=readInt("Pet age: ");boolean ok=dao.addPet(id,n,read("Species: "),read("Breed: "),age,read("Notes: "));done(ok,"PET_REGISTERED","Pet "+n+" for client "+id);}
 private void editClient(){showList(dao.clients());int id=readInt("Client ID: ");done(dao.updateClient(id,read("Full name: "),read("Contact: "),read("Email: "),read("Address: ")),"CLIENT_UPDATED","Client "+id);}
 private void editPet(){showList(dao.clients());int client=readInt("Client ID: ");showList(dao.petsForClient(client));int id=readInt("Pet ID: ");String name=read("Pet name: "),species=read("Species: "),breed=read("Breed: ");int age=readInt("Age: ");done(dao.updatePet(id,name,species,breed,age,read("Notes: ")),"PET_UPDATED","Pet "+id);}
 private void deactivate(){showList(dao.clients());int id=readInt("Client ID to deactivate: ");done(dao.deactivateClient(id),"CLIENT_DEACTIVATED","Client "+id);}
 private void schedule(){
  showList(dao.clients());int c=readInt("Client ID: ");showList(dao.petsForClient(c));int p=readInt("Pet ID: ");
  String date=read("Appointment date (YYYY-MM-DD): "),time=read("Appointment time (e.g. 10:00 AM): ");
  if(dao.appointmentExistsAt(date,time)){System.out.println("That date/time is already booked. Choose another slot.");return;}
  String service=read("Service type: "),groomer=read("Assigned groomer username: ");
  done(dao.addAppointment(c,p,date,time,service,groomer),"APPOINTMENT_CREATED","Pet ID "+p+" on "+date+" "+time);
 }
 private void edit(){showList(dao.appointments(""));int id=readInt("Appointment ID: ");String d=read("New date YYYY-MM-DD: "),t=read("New time: "),s=read("Service: "),g=read("Groomer username: "),st=read("Status (SCHEDULED/IN_PROGRESS/COMPLETED/CANCELLED): ").toUpperCase();done(dao.updateAppointment(id,d,t,s,g,st),"APPOINTMENT_UPDATED","Appointment "+id);}
 private void cancel(){showList(dao.appointments(""));int id=readInt("Appointment ID to cancel: ");done(dao.cancelAppointment(id),"APPOINTMENT_CANCELLED","Appointment "+id);}
 private void history(){int id=readInt("Client ID: ");showList(dao.clientHistory(id));}
 private void payment(){
  showList(dao.appointments(""));int id=readInt("Appointment ID: ");double amount;
  try{amount=Double.parseDouble(read("Total amount: "));if(amount<0)throw new NumberFormatException();}catch(NumberFormatException e){System.out.println("Invalid amount.");return;}
  String method=read("Payment method (Cash/Other): ");if(dao.pay(id,amount,method)){logs.log(user.id(),user.username(),"PAYMENT_RECORDED","Appointment "+id+", amount "+amount);System.out.println("\n===== PET GROOMING RECEIPT =====\nAppointment: "+id+"\nAmount: PHP "+String.format("%.2f",amount)+"\nMethod: "+method+"\nStatus: PAID\n===============================");}else System.out.println("Payment could not be saved. Check appointment ID or existing payment.");
 }
 private void done(boolean ok,String action,String detail){System.out.println(ok?"Operation successful.":"Operation failed. Check the entered IDs and details.");if(ok)logs.log(user.id(),user.username(),action,detail);}
 private void showList(List<String> a){if(a.isEmpty())System.out.println("No records found.");else a.forEach(System.out::println);}
 private String read(String p){System.out.print(p);return in.nextLine().trim();}
 private int readInt(String p){while(true){try{return Integer.parseInt(read(p));}catch(Exception e){System.out.println("Enter a valid number.");}}}
}
