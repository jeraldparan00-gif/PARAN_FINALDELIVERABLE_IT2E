package dao;
import java.sql.*;
public final class DatabaseInitializer {
 private DatabaseInitializer(){}
 public static void initialize(){
  String[] sql={
   "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, password TEXT NOT NULL, roles TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'PENDING')",
   "CREATE TABLE IF NOT EXISTS activity_logs (id INTEGER PRIMARY KEY AUTOINCREMENT,user_id INTEGER,username TEXT,action TEXT NOT NULL,details TEXT,created_at TEXT NOT NULL DEFAULT (datetime('now','localtime')))",
   "CREATE TABLE IF NOT EXISTS clients (client_id INTEGER PRIMARY KEY AUTOINCREMENT,full_name TEXT NOT NULL,contact_number TEXT,email TEXT,address TEXT,registration_date TEXT NOT NULL DEFAULT (date('now','localtime')),active INTEGER NOT NULL DEFAULT 1)",
   "CREATE TABLE IF NOT EXISTS pets (pet_id INTEGER PRIMARY KEY AUTOINCREMENT,client_id INTEGER NOT NULL,pet_name TEXT NOT NULL,species TEXT,breed TEXT,age INTEGER,notes TEXT,FOREIGN KEY(client_id) REFERENCES clients(client_id))",
   "CREATE TABLE IF NOT EXISTS appointments (appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,client_id INTEGER NOT NULL,pet_id INTEGER NOT NULL,appointment_date TEXT NOT NULL,appointment_time TEXT NOT NULL,service_type TEXT NOT NULL,status TEXT NOT NULL DEFAULT 'SCHEDULED',groomer_assigned TEXT,service_notes TEXT,created_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),FOREIGN KEY(client_id) REFERENCES clients(client_id),FOREIGN KEY(pet_id) REFERENCES pets(pet_id))",
   "CREATE TABLE IF NOT EXISTS payments (transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,appointment_id INTEGER NOT NULL UNIQUE,total_amount REAL NOT NULL,payment_method TEXT NOT NULL,payment_status TEXT NOT NULL DEFAULT 'PAID',date_paid TEXT NOT NULL DEFAULT (datetime('now','localtime')),FOREIGN KEY(appointment_id) REFERENCES appointments(appointment_id))"
  };
  try(Connection c=DatabaseConnection.getConnection();Statement s=c.createStatement()){for(String q:sql)s.execute(q);
   s.executeUpdate("INSERT OR IGNORE INTO users(username,password,roles,status) VALUES('admin','admin123','ADMIN','ACTIVE')");}
  catch(SQLException e){throw new IllegalStateException("Database initialization failed: "+e.getMessage(),e);}
 }
}
