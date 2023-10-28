# Blablakar

This is a sort of code challenge / technical overview for illustrating my knowledge about Java development following
clean code principles and clean architectures.

## 1 What is blablakar

Blablakar is yet another tool for not traveling alone and save some money. You can register as a user and share your
trips with another users. You can also request for a seat in a trip that another user is going to do.

### 1.1 Users

#### 1.1.1 Register as a user

A person can register as a user in the app providing an email, a username and a password.

#### 1.1.2 Login as a user

A user can log in into Blablakar providing his/her email and password. Then, he/she will be granted authorization to use
the remaining endpoints.

### 1.2 Vehicles

#### 1.2.1 Create a vehicle

A user can create a vehicle providing its model, number of seats and license plate.
Then, the user who created the vehicle becomes the vehicle owner, and the vehicle is added into the owner's collection of
vehicles.

#### 1.2.2 Update a vehicle

A vehicle owner can update the information about the vehicle:

- The model
- The license plate
- The number of seats.

There must not be more than one vehicle with the same license plate.

#### 1.2.3 Delete a vehicle

A vehicle owner can delete a vehicle from his/her collection of vehicles.

### 1.3 Trips

#### 1.3.1 Create a trip

A vehicle owner can create a trip providing the following information:

- A Vehicle from his/her collection.
- The seats available for this trip.
- A Trip name. This is optional.
- A trip date. The date must be after the current date of the creation.
- Locations for origin and destination.

The trip status will be set to `PENDING` which represents an initial state.

#### 1.3.2 Update a trip

A vehicle owner can update the following trip information if the trip status is not `COMPLETED`:

- A Vehicle from his/her collection of vehicles.
- The seats available for this trip.
- A Trip name.
- A trip date. The date must be after the current date of the creation.
- Locations for origin and destination.

If the information is modified (excepting the trip name) and any seat is confirmed or requested, the users will be notified.

#### 1.3.3 Delete a trip

A vehicle owner can delete one of his **pending** trips and the users requesting a seat or confirmed seats will be notified.

#### 1.3.4 Request for a seat in a trip

A user can request for an available seat in a pending trip. Then, the seat status will change from `AVAILABLE` to `REQUESTED`, the user
will be linked to the request and the owner will be notified.

#### 1.3.5 Accept/Reject a seat request in trip

A vehicle owner can reject or accept a request for a seat.

- If the vehicle owner rejects a request for a seat, then the request changes from `REQUESTED` to `REJECTED` and the user is notified.
- If the vehicle owner accepts a request for a seat, then the request changes from `REQUESTED` to `ACCEPTED` and the user is notified.

#### 1.3.6 Withdraw from a trip

A user that requests a seat in a trip can withdraw a `REQUESTED` or `ACCEPTED`request for a seat in any `PENDING` trip. Then, the vehicle
owner will be notified and the seat will be available.

#### 1.3.7 Complete a trip

The vehicle owner can complete a trip when the trip date has past. Then, no seat can be requested.

## 2 Blablakar vocabulary and terms

### 2.1 User

- **Person**: Any anonymous person.
- **User**: A person that has registered as a user in the system
- **Vehicle owner**: A user that has at least one vehicle in its collection of vehicles.

### 2.2 Vehicle

- **Model**: The model describing a vehicle. For example, _Dacia Sandero_.
- **License plate**: European official identifier for a vehicle. It is composed by two letters at the beginning, then 4 numbers and 3 non
  vowels for example, _ES1234BCD_