import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.LocalDate;
import java.util.*;
import com.sun.net.httpserver.*;
import java.nio.charset.StandardCharsets;

public class HospitalApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            return;
        }

        String mode = args[0].toLowerCase();

        if (mode.equals("server")) {
            int port = args.length > 1 ? Integer.parseInt(args[1]) : 9000;
            startServer(port);
        } else if (mode.equals("client")) {
            String host = args.length > 2 ? args[1] : "localhost";
            int port = args.length > 2 ? Integer.parseInt(args[2]) : 
                      (args.length > 1 ? Integer.parseInt(args[1]) : 9000);
            startClient(host, port);
        } else {
            System.out.println("Invalid mode: " + mode);
        }
    }


    private static void startServer(int port) {
        HospitalServer.startServer(port);
    }

    private static void startClient(String host, int port) {
        HospitalClient.startClient(host, port);
    }
}

// ============= ABSTRACT PERSON CLASS =============
abstract class Person {
    protected String id;
    protected String name;
    protected String phone;
    protected String email;
    protected String specialization;

    public Person(String id, String name, String phone, String email, String specialization) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.specialization = specialization;
    }

    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Role: %s | Phone: %s | Email: %s",
                id, name, getRole(), phone, email);
    }

}

// ============= TREATABLE INTERFACE =============
interface Treatable {
    String getStatus();
    String getPrescription();
    void updateMedicalHistory(String record);
}

// ============= DOCTOR CLASS =============
class Doctor extends Person {
    public Doctor(String id, String name, String phone, String email, String specialization) {
        super(id, name, phone, email, specialization);
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public String toString() {
        return super.toString() + " | Specialization: " + specialization;
    }
}

// ============= PATIENT CLASS =============
class Patient extends Person implements Treatable {
    private List<String> medicalHistory;
    private List<String> prescriptions;
    private String currentStatus;

    public Patient(String id, String name, String phone, String email) {
        super(id, name, phone, email, "Patient");
        this.medicalHistory = new ArrayList<>();
        this.prescriptions = new ArrayList<>();
        this.currentStatus = "Healthy";
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String getStatus() {
        return currentStatus;
    }

    @Override
    public String getPrescription() {
        if (prescriptions.isEmpty()) {
            return "No active prescriptions";
        }
        return String.join(", ", prescriptions);
    }

    @Override
    public void updateMedicalHistory(String record) {
        medicalHistory.add(record + " [" + LocalDate.now() + "]");
    }

    public void addPrescription(String prescription) {
        prescriptions.add(prescription);
    }

    public List<String> getMedicalHistory() {
        return new ArrayList<>(medicalHistory);
    }

    @Override
    public String toString() {
        return super.toString() + " | Status: " + currentStatus + 
               " | Medical Records: " + medicalHistory.size();
    }
}

// ============= RECORD MANAGER CLASS =============
class RecordManager {
    private static final String PATIENTS_FILE = "patients.txt";
    private static final String DOCTORS_FILE = "doctors.txt";
    private static final String DELIMITER = "|";

    public static List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    Patient patient = new Patient(parts[0].trim(), parts[1].trim(), 
                                                 parts[2].trim(), parts[3].trim());
                    if (parts.length > 4) {
                        String[] history = parts[4].split(";");
                        for (String record : history) {
                            if (!record.trim().isEmpty()) {
                                patient.updateMedicalHistory(record.trim());
                            }
                        }
                    }
                    patients.add(patient);
                }
            }
        } catch (IOException e) {
            System.out.println("Info: patients.txt not found. Starting with empty patient list.");
        }
        return patients;
    }

    public static List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    Doctor doctor = new Doctor(parts[0].trim(), parts[1].trim(), 
                                              parts[2].trim(), parts[3].trim(), parts[4].trim());
                    doctors.add(doctor);
                }
            }
        } catch (IOException e) {
            System.out.println("Info: doctors.txt not found. Starting with empty doctor list.");
        }
        return doctors;
    }

    public static void savePatients(List<Patient> patients) {
        try (FileWriter writer = new FileWriter(PATIENTS_FILE)) {
            for (Patient patient : patients) {
                StringBuilder line = new StringBuilder();
                line.append(patient.getId()).append(DELIMITER)
                    .append(patient.getName()).append(DELIMITER)
                    .append(patient.getPhone()).append(DELIMITER)
                    .append(patient.getEmail());
                
                if (!patient.getMedicalHistory().isEmpty()) {
                    line.append(DELIMITER).append(String.join(";", patient.getMedicalHistory()));
                }
                
                writer.write(line.toString());
                writer.write("\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving patients: " + e.getMessage());
        }
    }

    public static void saveDoctors(List<Doctor> doctors) {
        try (FileWriter writer = new FileWriter(DOCTORS_FILE)) {
            for (Doctor doctor : doctors) {
                StringBuilder line = new StringBuilder();
                line.append(doctor.getId()).append(DELIMITER)
                    .append(doctor.getName()).append(DELIMITER)
                    .append(doctor.getPhone()).append(DELIMITER)
                    .append(doctor.getEmail()).append(DELIMITER)
                    .append(doctor.getSpecialization());
                
                writer.write(line.toString());
                writer.write("\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving doctors: " + e.getMessage());
        }
    }
}


class HospitalServer {
    private static final List<Doctor> doctors = new ArrayList<>();
    private static final List<Patient> patients = new ArrayList<>();
    private static DatagramSocket udpSocket;

    public static void startServer(int port) {
        System.out.println("========== Hospital Server Starting (HTTP + UDP) ==========");
        System.out.println("Loading data from files...");

        doctors.addAll(RecordManager.loadDoctors());
        patients.addAll(RecordManager.loadPatients());

        System.out.println("Loaded " + doctors.size() + " doctors");
        System.out.println("Loaded " + patients.size() + " patients");

        try {
            // Start HTTP Server
            HttpServer httpServer = HttpServer.create(new InetSocketAddress(port), 0);
            httpServer.createContext("/api/doctors", new DoctorHandler(doctors, patients));
            httpServer.createContext("/api/patients", new PatientHandler(doctors, patients));
            httpServer.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(10));
            httpServer.start();
            System.out.println("\nHTTP Server listening on port " + port + "...");

            // Start UDP Server for notifications
            udpSocket = new DatagramSocket(port + 1);
            new Thread(() -> startUDPListener()).start();
            System.out.println("UDP Notification Server listening on port " + (port + 1) + "...\n");

            System.out.println("Server ready! Endpoints:");
            System.out.println("  GET  /api/doctors           - List all doctors");
            System.out.println("  GET  /api/doctors?id=ID     - View doctor");
            System.out.println("  POST /api/doctors           - Add doctor");
            System.out.println("  PUT  /api/doctors?id=ID     - Update doctor");
            System.out.println("  DELETE /api/doctors?id=ID   - Delete doctor");
            System.out.println("  (Same for /api/patients)\n");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void startUDPListener() {
        try {
            byte[] buffer = new byte[1024];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                udpSocket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                System.out.println("[UDP Notification] " + message);
            }
        } catch (IOException e) {
            System.out.println("UDP listener error: " + e.getMessage());
        }
    }
}

// ============= DOCTOR HTTP HANDLER =============
class DoctorHandler implements HttpHandler {
    private List<Doctor> doctors;

    public DoctorHandler(List<Doctor> doctors, List<Patient> patients) {
        this.doctors = doctors;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String query = exchange.getRequestURI().getQuery();
        String response = "";
        int statusCode = 200;

        try {
            switch (method) {
                case "GET":
                    response = handleGet(query);
                    break;
                case "POST":
                    String body = readBody(exchange);
                    response = handlePost(body);
                    break;
                case "PUT":
                    body = readBody(exchange);
                    response = handlePut(query, body);
                    break;
                case "DELETE":
                    response = handleDelete(query);
                    break;
                default:
                    response = "ERROR: Unsupported method";
                    statusCode = 405;
            }
        } catch (Exception e) {
            response = "ERROR: " + e.getMessage();
            statusCode = 400;
        }

        exchange.getResponseHeaders().set("Content-Type", "text/plain");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String handleGet(String query) {
        if (query == null) {
            return listDoctors();
        }
        String[] params = query.split("=");
        if (params.length == 2 && params[0].equals("id")) {
            return viewDoctor(params[1]);
        }
        return "ERROR: Invalid query parameters";
    }

    private String handlePost(String body) {
        String[] parts = body.split("&");
        if (parts.length >= 5) {
            Map<String, String> params = parseParams(parts);
            return addDoctor(params.get("id"), params.get("name"), params.get("phone"), 
                           params.get("email"), params.get("specialization"));
        }
        return "ERROR: Invalid doctor data";
    }

    private String handlePut(String query, String body) {
        if (query == null) return "ERROR: Doctor ID required";
        String id = query.split("=")[1];
        String[] parts = body.split("&");
        Map<String, String> params = parseParams(parts);
        return updateDoctor(id, params.get("field"), params.get("value"));
    }

    private String handleDelete(String query) {
        if (query == null) return "ERROR: Doctor ID required";
        String id = query.split("=")[1];
        return deleteDoctor(id);
    }

    private String listDoctors() {
        if (doctors.isEmpty()) {
            return "INFO: No doctors available";
        }
        StringBuilder sb = new StringBuilder("DOCTORS_LIST\n");
        for (Doctor doctor : doctors) {
            sb.append(doctor.toString()).append("\n");
        }
        return sb.toString();
    }

    private String viewDoctor(String id) {
        Doctor doctor = findDoctor(id);
        if (doctor == null) {
            return "ERROR: Doctor not found";
        }
        return "OK: " + doctor;
    }

    private String addDoctor(String id, String name, String phone, String email, String specialization) {
        if (findDoctor(id) != null) {
            return "ERROR: Doctor with ID " + id + " already exists";
        }
        Doctor doctor = new Doctor(id, name, phone, email, specialization);
        doctors.add(doctor);
        RecordManager.saveDoctors(doctors);
        return "SUCCESS: Doctor added - " + doctor.getName();
    }

    private String updateDoctor(String id, String field, String value) {
        Doctor doctor = findDoctor(id);
        if (doctor == null) {
            return "ERROR: Doctor not found";
        }
        if (field.equals("phone")) {
            doctor.setPhone(value);
        } else if (field.equals("email")) {
            doctor.setEmail(value);
        } else {
            return "ERROR: Invalid field for update";
        }
        RecordManager.saveDoctors(doctors);
        return "SUCCESS: Doctor updated";
    }

    private String deleteDoctor(String id) {
        Doctor doctor = findDoctor(id);
        if (doctor == null) {
            return "ERROR: Doctor not found";
        }
        doctors.remove(doctor);
        RecordManager.saveDoctors(doctors);
        return "SUCCESS: Doctor deleted";
    }

    private Doctor findDoctor(String id) {
        for (Doctor doctor : doctors) {
            if (doctor.getId().equals(id)) {
                return doctor;
            }
        }
        return null;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody()));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        return body.toString();
    }

    private Map<String, String> parseParams(String[] parts) {
        Map<String, String> params = new HashMap<>();
        for (String part : parts) {
            String[] kv = part.split("=");
            if (kv.length == 2) {
                params.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return params;
    }
}

// ============= PATIENT HTTP HANDLER =============
class PatientHandler implements HttpHandler {
    private List<Patient> patients;

    public PatientHandler(List<Doctor> doctors, List<Patient> patients) {
        this.patients = patients;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String query = exchange.getRequestURI().getQuery();
        String response = "";
        int statusCode = 200;

        try {
            switch (method) {
                case "GET":
                    response = handleGet(query);
                    break;
                case "POST":
                    String body = readBody(exchange);
                    response = handlePost(body);
                    break;
                case "PUT":
                    body = readBody(exchange);
                    response = handlePut(query, body);
                    break;
                case "DELETE":
                    response = handleDelete(query);
                    break;
                default:
                    response = "ERROR: Unsupported method";
                    statusCode = 405;
            }
        } catch (Exception e) {
            response = "ERROR: " + e.getMessage();
            statusCode = 400;
        }

        exchange.getResponseHeaders().set("Content-Type", "text/plain");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String handleGet(String query) {
        if (query == null) {
            return listPatients();
        }
        String[] params = query.split("=");
        if (params.length == 2 && params[0].equals("id")) {
            return viewPatient(params[1]);
        }
        return "ERROR: Invalid query parameters";
    }

    private String handlePost(String body) {
        String[] parts = body.split("&");
        if (parts.length >= 4) {
            Map<String, String> params = parseParams(parts);
            return addPatient(params.get("id"), params.get("name"), params.get("phone"), params.get("email"));
        }
        return "ERROR: Invalid patient data";
    }

    private String handlePut(String query, String body) {
        if (query == null) return "ERROR: Patient ID required";
        String id = query.split("=")[1];
        String[] parts = body.split("&");
        Map<String, String> params = parseParams(parts);
        return updatePatient(id, params.get("phone"), params.get("email"));
    }

    private String handleDelete(String query) {
        if (query == null) return "ERROR: Patient ID required";
        String id = query.split("=")[1];
        return deletePatient(id);
    }

    private String listPatients() {
        if (patients.isEmpty()) {
            return "INFO: No patients available";
        }
        StringBuilder sb = new StringBuilder("PATIENTS_LIST\n");
        for (Patient patient : patients) {
            sb.append(patient.toString()).append("\n");
        }
        return sb.toString();
    }

    private String viewPatient(String id) {
        Patient patient = findPatient(id);
        if (patient == null) {
            return "ERROR: Patient not found";
        }
        return "OK: " + patient + "\nSTATUS: " + patient.getStatus() + 
               "\nPRESCRIPTIONS: " + patient.getPrescription();
    }

    private String addPatient(String id, String name, String phone, String email) {
        if (findPatient(id) != null) {
            return "ERROR: Patient with ID " + id + " already exists";
        }
        Patient patient = new Patient(id, name, phone, email);
        patients.add(patient);
        RecordManager.savePatients(patients);
        return "SUCCESS: Patient added - " + patient.getName();
    }

    private String updatePatient(String id, String phone, String email) {
        Patient patient = findPatient(id);
        if (patient == null) {
            return "ERROR: Patient not found";
        }
        patient.setPhone(phone);
        patient.setEmail(email);
        RecordManager.savePatients(patients);
        return "SUCCESS: Patient contact updated";
    }

    private String deletePatient(String id) {
        Patient patient = findPatient(id);
        if (patient == null) {
            return "ERROR: Patient not found";
        }
        patients.remove(patient);
        RecordManager.savePatients(patients);
        return "SUCCESS: Patient deleted";
    }

    private Patient findPatient(String id) {
        for (Patient patient : patients) {
            if (patient.getId().equals(id)) {
                return patient;
            }
        }
        return null;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody()));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        return body.toString();
    }

    private Map<String, String> parseParams(String[] parts) {
        Map<String, String> params = new HashMap<>();
        for (String part : parts) {
            String[] kv = part.split("=");
            if (kv.length == 2) {
                params.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return params;
    }
}

// ============= HOSPITAL CLIENT (HTTP + UDP) =============
class HospitalClient {
    private static String serverUrl;
    private static int udpPort;
    private static DatagramSocket udpSocket;

    public static void startClient(String host, int port) {
        udpPort = port + 1;
        serverUrl = "http://" + host + ":" + port;

        System.out.println("========== Hospital Management System - Client (HTTP + UDP) ==========");
        System.out.println("Connecting to Hospital Server on " + host + ":" + port + "...\n");

        try {
            udpSocket = new DatagramSocket();
            System.out.println("Connected to HTTP Server at " + serverUrl);
            System.out.println("UDP Notifications on port " + udpPort);
            System.out.println("Type 'help' for available commands\n");

            menuLoop();

        } catch (IOException e) {
            System.out.println("Error connecting to server: " + e.getMessage());
        } finally {
            if (udpSocket != null) udpSocket.close();
        }
    }

    private static void menuLoop() throws IOException {
        Scanner scanner = new Scanner(System.in);
        String choice;

        while (true) {
            printMenu();
            System.out.print("Enter choice: ");
            choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": addDoctor(scanner); break;
                case "2": viewDoctor(scanner); break;
                case "3": listDoctors(); break;
                case "4": updateDoctor(scanner); break;
                case "5": deleteDoctor(scanner); break;

                case "6": addPatient(scanner); break;
                case "7": viewPatient(scanner); break;
                case "8": listPatients(); break;
                case "9": updatePatient(scanner); break;
                case "10": deletePatient(scanner); break;

                case "help": printHelp(); break;
                case "exit":
                case "quit":
                    System.out.println("\nDisconnecting from server...");
                    return;

                default:
                    System.out.println("Invalid choice. Type 'help' for options.\n");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===== Hospital Management Menu =====");
        System.out.println("--- Doctor Operations ---");
        System.out.println("  1. Add Doctor               2. View Doctor");
        System.out.println("  3. List All Doctors        4. Update Doctor");
        System.out.println("  5. Delete Doctor");
        System.out.println("--- Patient Operations ---");
        System.out.println("  6. Add Patient             7. View Patient");
        System.out.println("  8. List All Patients       9. Update Patient");
        System.out.println("  10. Delete Patient");
        System.out.println("--- System ---");
        System.out.println("  help - Show detailed help  exit - Exit program");
    }

    private static void printHelp() {
        System.out.println("\n===== Hospital Management System - Help =====");
        System.out.println("Available Operations:\n");
        System.out.println("Doctor Management:");
        System.out.println("  1. Add Doctor - Register a new doctor");
        System.out.println("  2. View Doctor - View doctor details by ID");
        System.out.println("  3. List All Doctors - Display all registered doctors");
        System.out.println("  4. Update Doctor - Update doctor contact information");
        System.out.println("  5. Delete Doctor - Remove a doctor from system");
        System.out.println("\nPatient Management:");
        System.out.println("  6. Add Patient - Register a new patient");
        System.out.println("  7. View Patient - View patient details and medical records");
        System.out.println("  8. List All Patients - Display all registered patients");
        System.out.println("  9. Update Patient - Update patient contact information");
        System.out.println("  10. Delete Patient - Remove a patient from system");
        System.out.println("");
    }

    private static void addDoctor(Scanner scanner) {
        System.out.println("\n--- Add Doctor ---");
        System.out.print("Doctor ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Specialization: ");
        String specialization = scanner.nextLine().trim();

        String body = String.format("id=%s&name=%s&phone=%s&email=%s&specialization=%s", 
            id, urlEncode(name), phone, email, urlEncode(specialization));
        sendHttpRequest("POST", "/api/doctors", body);
        sendUDPNotification("Doctor added: " + name);
    }

    private static void viewDoctor(Scanner scanner) {
        System.out.print("\nDoctor ID: ");
        String id = scanner.nextLine().trim();
        sendHttpRequest("GET", "/api/doctors?id=" + id, null);
    }

    private static void listDoctors() {
        sendHttpRequest("GET", "/api/doctors", null);
    }

    private static void updateDoctor(Scanner scanner) {
        System.out.println("\n--- Update Doctor ---");
        System.out.print("Doctor ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Field (phone/email): ");
        String field = scanner.nextLine().trim();
        System.out.print("New value: ");
        String value = scanner.nextLine().trim();

        String body = String.format("field=%s&value=%s", field, urlEncode(value));
        sendHttpRequest("PUT", "/api/doctors?id=" + id, body);
        sendUDPNotification("Doctor updated: " + id);
    }

    private static void deleteDoctor(Scanner scanner) {
        System.out.print("\nDoctor ID: ");
        String id = scanner.nextLine().trim();
        sendHttpRequest("DELETE", "/api/doctors?id=" + id, null);
        sendUDPNotification("Doctor deleted: " + id);
    }

    private static void addPatient(Scanner scanner) {
        System.out.println("\n--- Add Patient ---");
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        String body = String.format("id=%s&name=%s&phone=%s&email=%s", 
            id, urlEncode(name), phone, email);
        sendHttpRequest("POST", "/api/patients", body);
        sendUDPNotification("Patient added: " + name);
    }

    private static void viewPatient(Scanner scanner) {
        System.out.print("\nPatient ID: ");
        String id = scanner.nextLine().trim();
        sendHttpRequest("GET", "/api/patients?id=" + id, null);
    }

    private static void listPatients() {
        sendHttpRequest("GET", "/api/patients", null);
    }

    private static void updatePatient(Scanner scanner) {
        System.out.println("\n--- Update Patient Contact ---");
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        String body = String.format("phone=%s&email=%s", phone, email);
        sendHttpRequest("PUT", "/api/patients?id=" + id, body);
        sendUDPNotification("Patient updated: " + id);
    }

    private static void deletePatient(Scanner scanner) {
        System.out.print("\nPatient ID: ");
        String id = scanner.nextLine().trim();
        sendHttpRequest("DELETE", "/api/patients?id=" + id, null);
        sendUDPNotification("Patient deleted: " + id);
    }

    private static void sendHttpRequest(String method, String endpoint, String body) {
        try {
            String fullUrl = serverUrl + endpoint;
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(new URI(fullUrl))
                .header("Content-Type", "application/x-www-form-urlencoded");

            HttpRequest request;
            switch (method) {
                case "GET":
                    request = requestBuilder.GET().build();
                    break;
                case "POST":
                    request = requestBuilder.POST(HttpRequest.BodyPublishers.ofString(body)).build();
                    break;
                case "PUT":
                    request = requestBuilder.PUT(HttpRequest.BodyPublishers.ofString(body)).build();
                    break;
                case "DELETE":
                    request = requestBuilder.DELETE().build();
                    break;
                default:
                    System.out.println("ERROR: Unsupported method");
                    return;
            }

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println(response.body());
            System.out.println();
        } catch (Exception e) {
            System.out.println("Communication error: " + e.getMessage());
        }
    }

    private static void sendUDPNotification(String message) {
        try {
            byte[] data = ("[UDP] " + message).getBytes();
            InetAddress address = InetAddress.getByName("localhost");
            DatagramPacket packet = new DatagramPacket(data, data.length, address, udpPort);
            udpSocket.send(packet);
        } catch (IOException e) {
            // UDP notifications are optional, don't block on error
        }
    }

    private static String urlEncode(String str) {
        try {
            return URLEncoder.encode(str, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            return str;
        }
    }
}