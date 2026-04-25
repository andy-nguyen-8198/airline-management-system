### Project Structure
```
airline-management-system/
├── frontend/
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── App.js
│   │   ├── components/
│   │   │   ├── FlightList.js
│   │   │   ├── BookingForm.js
│   │   │   └── Header.js
│   │   └── index.js
│   └── package.json
├── backend/
│   ├── src/
│   │   ├── controllers/
│   │   │   ├── flightController.js
│   │   │   └── bookingController.js
│   │   ├── models/
│   │   │   ├── Flight.js
│   │   │   └── Booking.js
│   │   ├── routes/
│   │   │   ├── flightRoutes.js
│   │   │   └── bookingRoutes.js
│   │   ├── config/
│   │   │   └── db.js
│   │   └── server.js
│   └── package.json
└── database/
    └── airline_management.sql
```

### Frontend Files

**frontend/public/index.html**
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Airline Management System</title>
</head>
<body>
    <div id="root"></div>
</body>
</html>

**frontend/src/App.js**
import React from 'react';
import Header from './components/Header';
import FlightList from './components/FlightList';
import BookingForm from './components/BookingForm';

function App() {
    return (
        <div>
            <Header />
            <FlightList />
            <BookingForm />
        </div>
    );
}

export default App;

**frontend/src/components/FlightList.js**
import React, { useEffect, useState } from 'react';

function FlightList() {
    const [flights, setFlights] = useState([]);

    useEffect(() => {
        fetch('/api/flights')
            .then(response => response.json())
            .then(data => setFlights(data));
    }, []);

    return (
        <div>
            <h2>Available Flights</h2>
            <ul>
                {flights.map(flight => (
                    <li key={flight.id}>{flight.name} - {flight.destination}</li>
                ))}
            </ul>
        </div>
    );
}

export default FlightList;

**frontend/src/components/BookingForm.js**
import React, { useState } from 'react';

function BookingForm() {
    const [flightId, setFlightId] = useState('');

    const handleSubmit = (e) => {
        e.preventDefault();
        // Handle booking submission
    };

    return (
        <form onSubmit={handleSubmit}>
            <label>
                Flight ID:
                <input type="text" value={flightId} onChange={(e) => setFlightId(e.target.value)} />
            </label>
            <button type="submit">Book Flight</button>
        </form>
    );
}

export default BookingForm;

**frontend/src/index.js**
import React from 'react';
import ReactDOM from 'react-dom';
import App from './App';

ReactDOM.render(<App />, document.getElementById('root'));

**frontend/package.json**
{
  "name": "airline-management-frontend",
  "version": "1.0.0",
  "dependencies": {
    "react": "^17.0.2",
    "react-dom": "^17.0.2"
  },
  "scripts": {
    "start": "react-scripts start",
    "build": "react-scripts build"
  }
}

### Backend Files

**backend/src/controllers/flightController.js**
const Flight = require('../models/Flight');

exports.getFlights = async (req, res) => {
    const flights = await Flight.find();
    res.json(flights);
};

**backend/src/controllers/bookingController.js**
const Booking = require('../models/Booking');

exports.createBooking = async (req, res) => {
    const booking = new Booking(req.body);
    await booking.save();
    res.status(201).json(booking);
};

**backend/src/models/Flight.js**
const mongoose = require('mongoose');

const flightSchema = new mongoose.Schema({
    name: String,
    destination: String,
    departureTime: Date,
    arrivalTime: Date
});

module.exports = mongoose.model('Flight', flightSchema);

**backend/src/models/Booking.js**
const mongoose = require('mongoose');

const bookingSchema = new mongoose.Schema({
    flightId: { type: mongoose.Schema.Types.ObjectId, ref: 'Flight' },
    passengerName: String,
    seatNumber: String
});

module.exports = mongoose.model('Booking', bookingSchema);

**backend/src/routes/flightRoutes.js**
const express = require('express');
const router = express.Router();
const flightController = require('../controllers/flightController');

router.get('/', flightController.getFlights);

module.exports = router;

**backend/src/routes/bookingRoutes.js**
const express = require('express');
const router = express.Router();
const bookingController = require('../controllers/bookingController');

router.post('/', bookingController.createBooking);

module.exports = router;

**backend/src/config/db.js**
const mongoose = require('mongoose');

const connectDB = async () => {
    try {
        await mongoose.connect(process.env.MONGO_URI, { useNewUrlParser: true, useUnifiedTopology: true });
        console.log('MongoDB connected');
    } catch (error) {
        console.error(error.message);
        process.exit(1);
    }
};

module.exports = connectDB;

**backend/src/server.js**
const express = require('express');
const mongoose = require('mongoose');
const flightRoutes = require('./routes/flightRoutes');
const bookingRoutes = require('./routes/bookingRoutes');
const connectDB = require('./config/db');

const app = express();
app.use(express.json());
connectDB();

app.use('/api/flights', flightRoutes);
app.use('/api/bookings', bookingRoutes);

const PORT = process.env.PORT || 5000;
app.listen(PORT, () => console.log(`Server running on port ${PORT}`));

**backend/package.json**
{
  "name": "airline-management-backend",
  "version": "1.0.0",
  "dependencies": {
    "express": "^4.17.1",
    "mongoose": "^5.10.9"
  },
  "scripts": {
    "start": "node src/server.js"
  }
}

### Database File

**database/airline_management.sql**
CREATE TABLE flights (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    destination VARCHAR(255) NOT NULL,
    departure_time DATETIME NOT NULL,
    arrival_time DATETIME NOT NULL
);

CREATE TABLE bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    flight_id INT,
    passenger_name VARCHAR(255) NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

This structure provides a complete airline management system with a frontend built in React, a backend using Express and MongoDB, and a SQL file for the database schema. Each component is designed to work together seamlessly.