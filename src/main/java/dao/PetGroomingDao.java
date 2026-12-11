package dao;
import java.sql.*;
import java.util.*;
public class PetGroomingDao {
 public boolean addClient(String n,String phone,String email,String address){
  return update("INSERT INTO clients(full_name,contact_number,email,address) VALUES(?,?,?,?)",n,phone,email,address);
 }
 public boolean addPet(int clientId,String name,String species,String breed,int age,String notes){
  return update("INSERT INTO pets(client_id,pet_name,species,breed,age,notes) VALUES(?,?,?,?,?,?)",clientId,name,species,breed,age,notes);
 }
 public List<String> clients(){
  return rows("SELECT client_id,full_name,contact_number,email FROM clients WHERE active=1 ORDER BY full_name");
 }
 public List<String> petsForClient(int id){
  return rows("SELECT pet_id,pet_name,species,breed,age FROM pets WHERE client_id=? ORDER BY pet_name",id);
 }
 public List<String> appointments(String filter){
  String sql="SELECT a.appointment_id,a.appointment_date,a.appointment_time,p.pet_name,c.full_name,a.service_type,a.status,COALESCE(a.groomer_assigned,'Unassigned') FROM appointments a JOIN clients c ON c.client_id=a.client_id JOIN pets p ON p.pet_id=a.pet_id ";
  if(filter==null||filter.isBlank()) return rows(sql+"ORDER BY a.appointment_date,a.appointment_time");
  return rows(sql+"WHERE a.appointment_date LIKE ? OR c.full_name LIKE ? OR p.pet_name LIKE ? ORDER BY a.appointment_date,a.appointment_time","%"+filter+"%","%"+filter+"%","%"+filter+"%");
 }
 public boolean appointmentExistsAt(String date,String time){
  return scalar("SELECT COUNT(*) FROM appointments WHERE appointment_date=? AND appointment_time=? AND status NOT IN ('CANCELLED')",date,time)>0;
 }
 public boolean addAppointment(int client,int pet,String date,String time,String service,String groomer){
  return update("INSERT INTO appointments(client_id,pet_id,appointment_date,appointment_time,service_type,groomer_assigned) SELECT ?,?,?,?,?,? WHERE EXISTS (SELECT 1 FROM pets WHERE pet_id=? AND client_id=?)",client,pet,date,time,service,groomer,pet,client);
 }
 public List<String> assignedAppointments(String groomer){
  return rows("SELECT a.appointment_id,a.appointment_date,a.appointment_time,p.pet_name,c.full_name,a.service_type,a.status,COALESCE(a.service_notes,'') FROM appointments a JOIN pets p ON p.pet_id=a.pet_id JOIN clients c ON c.client_id=a.client_id WHERE lower(a.groomer_assigned)=lower(?) ORDER BY a.appointment_date,a.appointment_time",groomer);
 }
 public boolean updateAppointmentStatus(int id,String status,String notes,String groomer){
  return update("UPDATE appointments SET status=?,service_notes=? WHERE appointment_id=? AND lower(groomer_assigned)=lower(?)",status,notes,id,groomer);
 }
 public boolean updateAppointment(int id,String date,String time,String service,String groomer,String status){
  return update("UPDATE appointments SET appointment_date=?,appointment_time=?,service_type=?,groomer_assigned=?,status=? WHERE appointment_id=?",date,time,service,groomer,status,id);
 }
 public boolean cancelAppointment(int id){return update("UPDATE appointments SET status='CANCELLED' WHERE appointment_id=? AND status<>'COMPLETED'",id);}
 public boolean pay(int appointment,double amount,String method){
  return update("INSERT INTO payments(appointment_id,total_amount,payment_method,payment_status) VALUES(?,?,?,'PAID') ON CONFLICT(appointment_id) DO UPDATE SET total_amount=excluded.total_amount,payment_method=excluded.payment_method,payment_status='PAID',date_paid=datetime('now','localtime')",appointment,amount,method);
 }
 public List<String> paymentHistory(){
  return rows("SELECT transaction_id,appointment_id,total_amount,payment_method,payment_status,date_paid FROM payments ORDER BY transaction_id DESC");
 }
 public List<String> monthlyReport(String month){
  List<String> out=new ArrayList<>();
  out.add("MONTH: "+month);
  out.add("Revenue: "+scalarDouble("SELECT COALESCE(SUM(total_amount),0) FROM payments WHERE substr(date_paid,1,7)=?",month));
  out.add("Completed appointments: "+scalar("SELECT COUNT(*) FROM appointments WHERE substr(appointment_date,1,7)=? AND status='COMPLETED'",month));
  out.add("Cancelled appointments: "+scalar("SELECT COUNT(*) FROM appointments WHERE substr(appointment_date,1,7)=? AND status='CANCELLED'",month));
  out.add("Most requested services:");
  out.addAll(rows("SELECT service_type,COUNT(*) AS total FROM appointments WHERE substr(appointment_date,1,7)=? GROUP BY service_type ORDER BY total DESC",month));
  out.add("Payment status:");
  out.addAll(rows("SELECT payment_status,COUNT(*) FROM payments WHERE substr(date_paid,1,7)=? GROUP BY payment_status",month));
  return out;
 }
 public boolean updateClient(int id,String name,String phone,String email,String address){
  return update("UPDATE clients SET full_name=?,contact_number=?,email=?,address=? WHERE client_id=? AND active=1",name,phone,email,address,id);
 }
 public boolean updatePet(int id,String name,String species,String breed,int age,String notes){
  return update("UPDATE pets SET pet_name=?,species=?,breed=?,age=?,notes=? WHERE pet_id=?",name,species,breed,age,notes,id);
 }
 public boolean deactivateClient(int id){return update("UPDATE clients SET active=0 WHERE client_id=?",id);}
 public List<String> clientHistory(int id){
  return rows("SELECT a.appointment_id,a.appointment_date,p.pet_name,a.service_type,a.status,a.service_notes FROM appointments a JOIN pets p ON p.pet_id=a.pet_id WHERE a.client_id=? ORDER BY a.appointment_date DESC",id);
 }
 private boolean update(String sql,Object... args){
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]); return p.executeUpdate()>0;
  }catch(SQLException e){System.out.println("Database error: "+e.getMessage());return false;}
 }
 private List<String> rows(String sql,Object...args){
  List<String> out=new ArrayList<>();
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
   try(ResultSet r=p.executeQuery()){ResultSetMetaData m=r.getMetaData();while(r.next()){StringJoiner j=new StringJoiner(" | ");for(int i=1;i<=m.getColumnCount();i++)j.add(m.getColumnLabel(i)+": "+Objects.toString(r.getObject(i),""));out.add(j.toString());}}
  }catch(SQLException e){System.out.println("Database error: "+e.getMessage());}return out;
 }
 private int scalar(String sql,Object...args){try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);try(ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):0;}}catch(SQLException e){return 0;}}
 private double scalarDouble(String sql,Object...args){try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);try(ResultSet r=p.executeQuery()){return r.next()?r.getDouble(1):0;}}catch(SQLException e){return 0;}}
}
