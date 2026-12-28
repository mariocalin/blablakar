# Blablakar functional specification

[Documentation](../README.md) / Functional

## 1 What is Blablakar

Blablakar helps you travel with other people. You can register as a user and share your trips with other users. You can
also request a seat in the trip of another user. [Vocabulary](#3-vocabulary) explains the terms, and
[Out of scope](#15-out-of-scope) says what Blablakar does not do.

The first version is a minimum viable product, the MVP: a user publishes a trip, and another one finds it, requests a
seat and gets the answer. This section has only the requirements of the MVP. The others are in
[After the MVP](#2-after-the-mvp).

Each feature has an id, such as `TRP-1`, and each of its requirements adds a number to it, such as `TRP-1.3`. The ids
do not change: if you remove a requirement, do not give its id to another one.
[Project status](project-status.md) says which requirements are implemented.

The diagram shows who can use each feature. A vehicle owner is also a user, so they can use the features of a user too.

```mermaid
flowchart LR
    person([Person])
    user([User])
    owner([Vehicle owner])

    subgraph Users
        USR1[USR-1 Register]
        USR2[USR-2 Log in]
    end

    subgraph Vehicles
        VEH1[VEH-1 Create a vehicle]
        VEH4[VEH-4 List the vehicles]
    end

    subgraph Trips
        TRP1[TRP-1 Create a trip]
        TRP3[TRP-3 Delete a trip]
        TRP4[TRP-4 Request a seat]
        TRP5[TRP-5 Accept or reject a request]
        TRP6[TRP-6 Withdraw from a trip]
        TRP8[TRP-8 Search for trips]
        TRP9[TRP-9 List the trips]
        TRP10[TRP-10 See a trip]
        TRP11[TRP-11 List the requests]
    end

    person --> USR1
    user --> USR2 & VEH1 & VEH4 & TRP4 & TRP6 & TRP8 & TRP9 & TRP10 & TRP11
    owner --> TRP1 & TRP3 & TRP5
    owner -. is a .-> user
```

### 1.1 Users

#### USR-1 Register as a user

- **USR-1.1** A person can register as a user with an email, a username and a password.
- **USR-1.2** There must not be more than one user with the same username.
- **USR-1.3** There must not be more than one user with the same email.
- **USR-1.4** The username has from 5 to 24 characters. It cannot have only spaces.
- **USR-1.5** The password has at least 6 characters, and at most 72 bytes in UTF-8. It cannot have only spaces.
- **USR-1.6** The email must be a complete address, such as `jane@mail.com`. `jane@localhost` is not valid.
- **USR-1.7** The email is the same in uppercase and in lowercase, to register and to log in. For example,
  `Jane@mail.com` and `jane@mail.com` are the same email.

#### USR-2 Log in as a user

- **USR-2.1** A user can log in with their email and password.
- **USR-2.2** Then, the user can use the rest of the features.

### 1.2 Vehicles

#### VEH-1 Create a vehicle

- **VEH-1.1** A user can create a vehicle with its model, number of seats and license plate.
- **VEH-1.2** Then, the user becomes the owner of the vehicle, and the vehicle is added to their vehicles.
- **VEH-1.3** There must not be more than one vehicle with the same license plate.
- **VEH-1.4** A vehicle has at least one seat.
- **VEH-1.5** The license plate must have the format that [License plate](#32-vehicle) describes.
- **VEH-1.6** The model has at most 100 characters, and it cannot be blank.
- **VEH-1.7** The user can give the registration date of the vehicle. This is optional: by default, it is the current
  date. Its year must be 1900 or later, and it cannot be after the current date, in UTC.

#### VEH-4 List the vehicles

- **VEH-4.1** A user can see the list of their vehicles.
- **VEH-4.2** Each vehicle of the list shows its model, number of seats, license plate and registration date.
- **VEH-4.3** The list is sorted by model, and then by license plate.

### 1.3 Trips

A trip has only one state in the MVP:

```mermaid
stateDiagram-v2
    [*] --> PENDING: The owner creates it (TRP-1)
    PENDING --> [*]: The owner deletes it before its date (TRP-3)
```

A request for a seat goes through these states:

```mermaid
stateDiagram-v2
    [*] --> REQUESTED: The user requests a seat (TRP-4)
    REQUESTED --> ACCEPTED: The owner accepts it (TRP-5.2)
    REQUESTED --> REJECTED: The owner rejects it (TRP-5.1)
    ACCEPTED --> REJECTED: The owner rejects it (TRP-5.5)
    REQUESTED --> [*]: The user withdraws (TRP-6)
    ACCEPTED --> [*]: The user withdraws (TRP-6)
    note right of REJECTED: It stays in the trip (TRP-4.4)
```

This is the usual path of a trip, from its creation until the user and the owner can agree where to meet:

```mermaid
sequenceDiagram
    actor owner as Vehicle owner
    participant app as Blablakar
    actor user as User

    owner ->> app: Create a trip (TRP-1)
    user ->> app: Search for trips (TRP-8)
    user ->> app: Request a seat (TRP-4)
    app -->> owner: Notify the request (TRP-4.2)
    owner ->> app: Accept the request (TRP-5.2)
    app -->> user: Notify the answer (TRP-5.3)
    user ->> app: See the trip (TRP-10)
    app -->> user: Email of the owner and license plate (TRP-10.4)
```

#### TRP-1 Create a trip

- **TRP-1.1** A vehicle owner can create a trip with a name, one of their vehicles, a trip date, an origin, a
  destination and a price.
- **TRP-1.2** The name of the trip has at most 200 characters, and it cannot be blank.
- **TRP-1.3** The trip date must be after the moment of the creation.
- **TRP-1.4** The owner can give the number of seats for this trip. This is optional: by default, the trip has all the
  seats of the vehicle.
- **TRP-1.5** The number of seats of the trip must be at least one, and it cannot be more than the seats of the vehicle.
- **TRP-1.6** A new trip has the status `PENDING`.
- **TRP-1.7** The latitude of the origin and the destination must be from -90 to 90, and the longitude from -180 to 180.
- **TRP-1.8** The year of the trip date, in UTC, is at most 9999.
- **TRP-1.9** The origin and the destination have a name, such as _Madrid_. It has at most 100 characters, and it cannot
  be blank. The name is only to show the place: Blablakar does not check that it matches the latitude and the longitude.
- **TRP-1.10** The price is what each user pays for a seat, in euros. It is from 0.01 to 999.99, with at most two
  decimals.

#### TRP-3 Delete a trip

- **TRP-3.1** A vehicle owner can delete one of their `PENDING` trips, before its date.
- **TRP-3.2** The users with a `REQUESTED` or `ACCEPTED` request are notified.

#### TRP-4 Request a seat in a trip

- **TRP-4.1** A user can request a seat in a `PENDING` trip. Then, the trip has a new request of the user, with the
  status `REQUESTED`.
- **TRP-4.2** The owner is notified of the request.
- **TRP-4.3** A user can have only one request for a seat in each trip.
- **TRP-4.4** A rejected request stays in the trip, so the user cannot request a seat in that trip again.
- **TRP-4.5** The vehicle owner cannot request a seat in their own trip.
- **TRP-4.6** A user cannot request a seat in a trip that has no available seats.
- **TRP-4.7** A request takes a seat while it is `REQUESTED` or `ACCEPTED`. When the owner rejects it, the seat is
  available again.
- **TRP-4.8** A user cannot request a seat in a trip whose date has passed, even if the trip is still `PENDING`.

#### TRP-5 Accept or reject a request

A vehicle owner can reject or accept a request for a seat in one of their trips.

- **TRP-5.1** If the owner rejects a request, it changes from `REQUESTED` to `REJECTED`.
- **TRP-5.2** If the owner accepts a request, it changes from `REQUESTED` to `ACCEPTED`.
- **TRP-5.3** The user is notified when the request is rejected or accepted.
- **TRP-5.4** The owner can reject or accept a request only while the trip is `PENDING`, and before its date.
- **TRP-5.5** The owner can also reject a request that they have accepted. Then, it changes from `ACCEPTED` to
  `REJECTED`.

#### TRP-6 Withdraw from a trip

- **TRP-6.1** A user can withdraw their `REQUESTED` or `ACCEPTED` request from a `PENDING` trip, before its date.
  Then, the seat is available again.
- **TRP-6.2** The request is removed, so the user can request a seat in that trip again.
- **TRP-6.3** The owner is notified of the withdrawal.

#### TRP-8 Search for trips

- **TRP-8.1** A user can search for `PENDING` trips with available seats, giving an origin, a destination and a day.
- **TRP-8.2** The results are the trips that start near the origin, end near the destination and take place that day.
  Near means at most 10 km in a straight line.
- **TRP-8.3** The results do not include the trips of the user.
- **TRP-8.4** The user gives the day with a time offset, such as `+01:00`. The day starts and ends at midnight in that
  offset.
- **TRP-8.5** The results do not include the trips whose date has passed, even if they are still `PENDING`.
- **TRP-8.6** The results do not include the trips in which the user has a request, whatever its status is. The user
  sees them in the list of `TRP-11`.
- **TRP-8.7** Each result shows the same data as `TRP-10.2`.
- **TRP-8.8** The results are sorted by trip date, with the earliest first.
- **TRP-8.9** The user sees the results in pages of at most 20 trips.

#### TRP-9 List the trips of a user

- **TRP-9.1** A user can see the list of the trips that they have created.
- **TRP-9.2** Each trip of the list shows its name, date, origin, destination, price, available seats and status.
- **TRP-9.3** The list is sorted by trip date, with the latest first.
- **TRP-9.4** The user sees the list in pages of at most 20 trips.

#### TRP-10 See a trip

- **TRP-10.1** A user can see a trip that is `PENDING`, that they have created, or in which they have a request.
- **TRP-10.2** The user sees the name, the date, the origin, the destination, the price, the available seats, the
  username of the owner and the model of the vehicle.
- **TRP-10.3** The owner also sees the requests of the trip, with the username of each user and the status of the
  request.
- **TRP-10.4** A user with an `ACCEPTED` request also sees the email of the owner and the license plate of the vehicle.
  The owner sees the email of the users with an `ACCEPTED` request. This is how they agree where to meet.

#### TRP-11 List the requests of a user

- **TRP-11.1** A user can see the list of the trips in which they have requested a seat, with the status of each
  request.
- **TRP-11.2** Each trip of the list shows the same data as `TRP-10.2`, and its status.
- **TRP-11.3** The list is sorted by trip date, with the latest first.
- **TRP-11.4** The user sees the list in pages of at most 20 trips.

### 1.4 Notifications

#### NOT-1 What is notified

- **NOT-1.1** The rules of the trips say when a user is notified: `TRP-3.2`, `TRP-4.2`, `TRP-5.3` and `TRP-6.3`.
- **NOT-1.2** A notification says what happened and to which trip: its name, its date, and the names of its origin and
  its destination.
- **NOT-1.3** The user who makes the change is not notified of it.
- **NOT-1.4** The notification of a request or of a withdrawal also gives the username of the user who makes it.

#### NOT-2 Channels

- **NOT-2.2** The first version has one channel: email. The notification goes to the email of the user.
- **NOT-2.3** A notification that cannot be sent does not stop the change that caused it. For example, the seat is
  requested even if the email to the owner fails.

### 1.5 Out of scope

Blablakar does not include these features, and there are no plans to add them:

- **Payments**: a trip has a price, but the users pay it outside Blablakar.
- **Check of the email**: nobody checks that the email belongs to the user.
- **Trips at the same time**: Blablakar does not check if a vehicle, or a user, is in two trips at the same time.
- **Changes in the account**: a user cannot change or recover their password, or delete their account.

## 2 After the MVP

The MVP works without these requirements. They add to the ones of the MVP, which still apply.

```mermaid
flowchart LR
    user([User])
    owner([Vehicle owner])
    app([Blablakar])

    subgraph Vehicles
        VEH2[VEH-2 Update a vehicle]
        VEH3[VEH-3 Delete a vehicle]
    end

    subgraph Trips
        TRP2[TRP-2 Update a trip]
        TRP7[TRP-7 Complete a trip]
    end

    subgraph Notifications
        NOT3[NOT-3 Notification preferences]
    end

    subgraph Ratings
        RAT1[RAT-1 Rate a user]
    end

    owner --> VEH2 & VEH3 & TRP2
    app --> TRP7
    user --> NOT3 & RAT1
    owner -. is a .-> user
```

### 2.1 Vehicles

#### VEH-2 Update a vehicle

- **VEH-2.1** A vehicle owner can update this information of one of their vehicles:
  - The model.
  - The license plate.
  - The number of seats.
- **VEH-2.2** The new license plate must not belong to another vehicle.
- **VEH-2.3** The new number of seats cannot be less than the seats of any `PENDING` trip of the vehicle.
- **VEH-2.4** The new values must follow the rules of a new vehicle: `VEH-1.4`, `VEH-1.5` and `VEH-1.6`.

#### VEH-3 Delete a vehicle

- **VEH-3.1** A vehicle owner can delete one of their vehicles.
- **VEH-3.2** A vehicle with `PENDING` trips cannot be deleted. Before the date of each trip, the owner can
  delete the trip or change its vehicle. After it, Blablakar completes the trip (`TRP-7`).

### 2.2 Trips

With `TRP-7`, a trip has a second state:

```mermaid
stateDiagram-v2
    [*] --> PENDING: The owner creates it (TRP-1)
    PENDING --> COMPLETED: Blablakar completes it 24 hours after its date (TRP-7)
    PENDING --> [*]: The owner deletes it before its date (TRP-3)
```

#### TRP-2 Update a trip

- **TRP-2.1** A vehicle owner can update this information of one of their `PENDING` trips, before its date:
  - The vehicle, which must be one of their vehicles.
  - The number of seats.
  - The name.
  - The trip date.
  - The origin and the destination.
- **TRP-2.2** The new trip date must be after the moment of the update.
- **TRP-2.3** If anything but the name changes, the users with a `REQUESTED` or `ACCEPTED` request are notified.
- **TRP-2.4** The seats of the trip cannot be less than the seats that are taken.
- **TRP-2.5** The seats of the trip cannot be more than the seats of its vehicle, or of the new vehicle if it
  changes.
- **TRP-2.6** The new values must follow the rules of a new trip: `TRP-1.2`, `TRP-1.5`, `TRP-1.7`, `TRP-1.8` and
  `TRP-1.9`.
- **TRP-2.7** The price cannot change, so that a user pays the price that they saw when they requested the seat.

#### TRP-7 Complete a trip

- **TRP-7.1** Blablakar completes each `PENDING` trip when 24 hours have passed since its date. Then, the trip changes
  to `COMPLETED`. The owner does not have to do anything. The trip date is the start of the trip, so the 24 hours give
  the users time to arrive.
- **TRP-7.2** Nobody can request a seat in a `COMPLETED` trip.
- **TRP-7.3** The requests that are still `REQUESTED` change to `REJECTED`. Their users are not notified, because the
  trip has already taken place.
- **TRP-7.4** If the trip has `ACCEPTED` requests, their users and the owner are notified that they can rate each other,
  as `RAT-1` explains.

#### TRP-10 See a trip

- **TRP-10.5** If the vehicle of a `COMPLETED` trip has been deleted, the trip does not show its model or license plate.

### 2.3 Notifications

#### NOT-1 What is notified

- **NOT-1.5** The notification of a change in a trip also gives the old and the new value of everything that changes. A
  vehicle is shown by its model.
- **NOT-1.6** The users are also notified in the cases of `TRP-2.3` and `TRP-7.4`.

#### NOT-2 Channels

- **NOT-2.1** A notification is sent through each channel that the user has turned on.

#### NOT-3 Notification preferences

- **NOT-3.1** A user can see which channels they have turned on.
- **NOT-3.2** A user can turn each channel on or off.
- **NOT-3.3** By default, email is on.
- **NOT-3.4** A user with every channel off gets no notifications.

### 2.4 Ratings

#### RAT-1 Rate a user

- **RAT-1.1** When a trip is `COMPLETED`, its owner and each user with an `ACCEPTED` request can rate each other.
- **RAT-1.2** A rating has from 1 to 5 stars.
- **RAT-1.3** A user can rate another user only once for each trip, and cannot change the rating.
- **RAT-1.4** A user can rate until 14 days after the trip is completed.
- **RAT-1.5** A rating is hidden until both users have rated each other, or until those 14 days have passed. This way,
  nobody can answer a bad rating with another one.
- **RAT-1.6** The data of a trip also shows the average of the ratings of its owner that are not hidden.

## 3 Vocabulary

### 3.1 User

- **Person**: Anybody who is not logged in.
- **User**: A person who has registered in Blablakar.
- **Vehicle owner**: A user who has at least one vehicle. The owner of a trip is the vehicle owner who created it.

### 3.2 Vehicle

- **Model**: The brand and the model of a vehicle. For example, _Dacia Sandero_.
- **Seats**: The seats of a vehicle for passengers, without the seat of the driver. For example, a _Dacia Sandero_ has
  4 seats.
- **License plate**: The identifier of a vehicle. Blablakar has its own format: two letters, four digits and three
  letters that are not vowels, all from A to Z, in uppercase and without spaces. For example, _ES1234BCD_.

### 3.3 Trip

- **Trip**: A journey in a vehicle, from an origin to a destination, that the owner shares with other users. It is
  `PENDING` until Blablakar completes it, and then it is `COMPLETED`. In the MVP it is always `PENDING`.
- **Trip date**: The date and the time when the trip starts.
- **Origin** and **destination**: The places where the trip starts and ends, as a name, a latitude and a longitude.
- **Price**: What each user pays to the owner for a seat in the trip, in euros.
- **Request**: What a user sends to get a seat in a trip. It is `REQUESTED` until the owner answers it, and then it is
  `ACCEPTED` or `REJECTED`. The owner can still reject a request that they have accepted.
- **Taken seat**: A seat of the trip with a `REQUESTED` or `ACCEPTED` request.
- **Available seat**: A seat of the trip that is not taken.

### 3.4 Rating

- **Rating**: The stars, from 1 to 5, that a user gives to another one after they share a trip.
