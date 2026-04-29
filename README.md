<!---
 Licensed to the Apache Software Foundation (ASF) under one or more
 contributor license agreements.  See the NOTICE file distributed with
 this work for additional information regarding copyright ownership.
 The ASF licenses this file to You under the Apache License, Version 2.0
 (the "License"); you may not use this file except in compliance with
 the License.  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
-->
# Airline Management System

A comprehensive airline information system built with Spring Boot that provides flight data, airline information, and airport details through integration with the AirLabs API.

## Features

- **Flight Information**: Real-time flight data and status updates
- **Airline Directory**: Comprehensive airline information and details
- **Airport Database**: Global airport information and codes
- **Web Interface**: User-friendly web interface built with Thymeleaf
- **REST API**: RESTful endpoints for programmatic access
- **AirLabs Integration**: Live data from AirLabs aviation database

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Java Version**: Java 21
- **Frontend**: Thymeleaf templates with Bootstrap
- **Database**: H2 (in-memory for development)
- **Build Tool**: Maven
- **API Integration**: AirLabs API

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- AirLabs API key (optional - defaults provided for demo)

## Installation

1. Clone the repository:
```bash
git clone https://github.com/andy-nguyen-8198/airline-management-system.git
cd airline-management-system
```

2. Build the application:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Configuration

### AirLabs API Key

To use live data, set your AirLabs API key as an environment variable:

```bash
export AIRLABS_API_KEY=your_api_key_here
```

Or update the `application.properties` file:
```properties
airlabs.api.key=your_api_key_here
```

## API Endpoints

### Airlines
- `GET /airlines` - List all airlines
- `GET /airlines/{id}` - Get airline details

### Airports
- `GET /airports` - List all airports
- `GET /airports/{id}` - Get airport details

### Flights
- `GET /flights` - List all flights
- `GET /flights/{id}` - Get flight details

## Web Interface

The application provides a web interface accessible at the root URL:

- **Home**: `http://localhost:8080/`
- **Airlines**: `http://localhost:8080/airlines`
- **Airports**: `http://localhost:8080/airports`
- **Flights**: `http://localhost:8080/flights`

## Project Structure

```
airline-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/airline/
│   │   │   ├── AirlineApplication.java
│   │   │   ├── config/
│   │   │   │   └── WebClientConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AirlineController.java
│   │   │   │   ├── AirportController.java
│   │   │   │   └── FlightController.java
│   │   │   ├── model/
│   │   │   │   ├── Airline.java
│   │   │   │   ├── Airport.java
│   │   │   │   ├── Flight.java
│   │   │   │   └── dto/
│   │   │   ├── service/
│   │   │   │   ├── AirlineService.java
│   │   │   │   ├── AirportService.java
│   │   │   │   ├── FlightService.java
│   │   │   │   └── impl/
│   │   │   └── config/
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data.sql
│   │       ├── static/css/
│   │       └── templates/
│   └── test/
│       └── java/com/airline/
│           └── service/
│               └── FlightServiceTest.java
├── database/
│   ├── README.md
│   └── schema.sql
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

## Docker Support

### Using Docker Compose

```bash
docker-compose up
```

### Building Docker Image

```bash
docker build -t airline-management-system .
docker run -p 8080:8080 airline-management-system
```

## Testing

Run the tests using Maven:

```bash
mvn test
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [AirLabs API](https://airlabs.co/) for providing aviation data
- [Spring Boot](https://spring.io/projects/spring-boot) for the framework
- [Thymeleaf](https://www.thymeleaf.org/) for templating
