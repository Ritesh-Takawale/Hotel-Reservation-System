# TODO: Integrate MySQL Database into Hotel Reservation System

- [x] Add JDBC imports (java.sql.*) to HotelReservation.java
- [x] Add database connection logic: Establish connection to MySQL database in a static block
- [x] Create the 'reservations' table if it doesn't exist with appropriate columns
- [x] Remove the ArrayList<Reservation> reservations field
- [ ] Modify reserveRoom() method: Use INSERT query and check for existing room
- [ ] Modify viewReservations() method: Use SELECT query to fetch and display reservations
- [ ] Modify getRoomNumber() method: Use SELECT query to get roomNumber by guestName
- [ ] Modify updateReservation() method: Use UPDATE query for checkInDate and checkOutDate
- [ ] Modify deleteReservation() method: Use DELETE query by guestName
- [ ] Add proper exception handling for SQL operations
- [ ] Ensure connection is managed properly
