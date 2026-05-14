HOSPITAL MANAGEMENT SYSTEM
Simple Terminal-Only Version
============================

RUNNING:
========

Terminal 1 - Start Server:
  cd src
  java HospitalApp server

Terminal 2 - Start Client:
  cd src
  java HospitalApp client

USE THE MENU
============
Enter choices 1-17 to:
- Manage Doctors (1-5)
- Manage Patients (6-10)
- Manage Appointments (11-14)
- Record Treatments (15-17)

Data automatically saves to:
- doctors.txt
- patients.txt
- appointments.log

CUSTOM OPTIONS:
===============
java HospitalApp server 8080           # Custom port
java HospitalApp client 8080           # Connect to custom port
java HospitalApp client hostname 9000  # Remote connection
