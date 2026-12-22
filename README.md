# Trip GraphQL Service

A Java 21 / Spring Boot GraphQL service that retrieves trips and their passengers. The application includes an in-memory sample catalog and exposes GraphQL over HTTP.

## Run

```powershell
mvn spring-boot:run
```

Endpoints:

- GraphQL API: `http://localhost:8080/graphql`
- GraphiQL browser: `http://localhost:8080/graphiql`

## Query all trips

```graphql
query {
  trips {
    tripName
    startDate
    endDate
    startCity
    endCity
    modeOfTransport
    fare
    passenger {
      name
      age
      gender
    }
  }
}
```

From PowerShell:

```powershell
$body = @{ query = '{ trips { tripName startDate endDate startCity endCity modeOfTransport fare passenger { name age gender } } }' } | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:8080/graphql' -Method Post -ContentType 'application/json' -Body $body
```

## Query by trip name

```graphql
query FindTrip($name: String!) {
  tripByName(tripName: $name) {
    tripName
    fare
    passenger {
      name
    }
  }
}
```

Variables:

```json
{
  "name": "European Weekend"
}
```

The name lookup ignores leading/trailing whitespace and letter case. Dates are returned in ISO-8601 `yyyy-MM-dd` format. A missing name returns `null`.

## Query by start city

Use a literal city value to retrieve every trip starting there:

```graphql
query {
  tripsByStartCity(startCity: "San Francisco") {
    tripName
    startCity
    endCity
    fare
    passenger {
      name
    }
  }
}
```

The city lookup ignores leading/trailing whitespace and letter case. It returns an empty list when no trips match.

## Java client

Start the GraphQL service in the first PowerShell terminal:

```powershell
mvn spring-boot:run
```

Run the standalone client from a second terminal. Query all trips:

```powershell
mvn exec:java "-Dexec.mainClass=org.example.client.TripGraphQlClientMain" "-Dexec.args=all"
```

Query by trip name:

```powershell
mvn exec:java "-Dexec.mainClass=org.example.client.TripGraphQlClientMain" "-Dexec.args=name European Weekend"
```

Query by start city:

```powershell
mvn exec:java "-Dexec.mainClass=org.example.client.TripGraphQlClientMain" "-Dexec.args=city San Francisco"
```

The client uses `http://localhost:8080/graphql` by default. To target another endpoint:

```powershell
$env:TRIP_GRAPHQL_URL = 'http://another-host:8080/graphql'
```

Stop the server by pressing `Ctrl+C` in its terminal.

### Run the client from IntelliJ

Create an Application run configuration with:

- Main class: `org.example.client.TripGraphQlClientMain`
- Working directory: `C:\src\restProject1`
- Program arguments: choose one of the following
  - leave blank (or use `all`) to retrieve all trips
  - `name European Weekend` to retrieve one trip by name
  - `city San Francisco` to retrieve trips by start city

The GraphQL server must already be running. For a non-default endpoint, add an environment variable such as `TRIP_GRAPHQL_URL=http://another-host:8080/graphql` to the client run configuration.

## Test and package

```powershell
mvn clean verify
java -jar target/restProject1-1.0-SNAPSHOT.jar
```

