# Project status

[Documentation](../README.md) / Functional

Which requirements of the product are implemented. The ids are the ones of the
[functional specification](specification.md), which explains each requirement.

## MVP

| Id         | Requirement                                              | Status                       |
|------------|----------------------------------------------------------|------------------------------|
| `USR-1.1`  | Register with an email, a username and a password        | Done                         |
| `USR-1.2`  | Only one user with the same username                     | Done                         |
| `USR-1.3`  | Only one user with the same email                        | Done                         |
| `USR-1.4`  | The username has from 5 to 24 characters                 | Done                         |
| `USR-1.5`  | The password has from 6 characters to 72 bytes           | Done                         |
| `USR-1.6`  | The email is a complete address                          | Done                         |
| `USR-1.7`  | The email ignores uppercase and lowercase                | Done                         |
| `USR-2.1`  | Log in with the email and the password                   | Done                         |
| `USR-2.2`  | Use the endpoints after logging in                       | Done                         |
| `VEH-1.1`  | Create a vehicle                                         | Done                         |
| `VEH-1.2`  | The creator owns the vehicle                             | Done                         |
| `VEH-1.3`  | Only one vehicle with the same license plate             | Done                         |
| `VEH-1.4`  | A vehicle has at least one seat                          | Done                         |
| `VEH-1.5`  | The license plate has the right format                   | Done                         |
| `VEH-1.6`  | The model has at most 100 characters                     | Done                         |
| `VEH-1.7`  | The registration date is optional, from 1900 to today    | Done                         |
| `VEH-4.1`  | List the vehicles of a user                              | Pending                      |
| `VEH-4.2`  | The data of each vehicle of the list                     | Pending                      |
| `VEH-4.3`  | The list is sorted by model and license plate            | Pending                      |
| `TRP-1.1`  | Create a trip                                            | Done                         |
| `TRP-1.2`  | The trip has a name of at most 200 characters            | Done                         |
| `TRP-1.3`  | The trip date is in the future                           | Done                         |
| `TRP-1.4`  | By default, the trip has the seats of the vehicle        | Done                         |
| `TRP-1.5`  | From one seat to the seats of the vehicle                | Done                         |
| `TRP-1.6`  | A new trip is `PENDING`                                  | Done                         |
| `TRP-1.7`  | The latitude and the longitude are in range              | Done                         |
| `TRP-1.8`  | The year of the trip date is at most 9999                | Done                         |
| `TRP-1.9`  | The origin and the destination have a name               | Pending                      |
| `TRP-1.10` | The trip has a price for each seat                       | Pending                      |
| `TRP-3.1`  | Delete a pending trip before its date                    | Pending                      |
| `TRP-3.2`  | Notify the users of the deletion                         | Pending                      |
| `TRP-4.1`  | Request a seat                                           | Done                         |
| `TRP-4.2`  | Notify the owner of the request                          | Done                         |
| `TRP-4.3`  | One request for each user and trip                       | Done                         |
| `TRP-4.4`  | A rejected user cannot request again                     | Done                         |
| `TRP-4.5`  | The owner cannot request a seat                          | Done                         |
| `TRP-4.6`  | No requests when there are no available seats            | Done                         |
| `TRP-4.7`  | Requested and accepted requests take a seat              | Done                         |
| `TRP-4.8`  | No requests in a trip whose date has passed              | Done                         |
| `TRP-5.1`  | Reject a request                                         | Pending                      |
| `TRP-5.2`  | Accept a request                                         | Pending                      |
| `TRP-5.3`  | Notify the user of the answer                            | Pending                      |
| `TRP-5.4`  | Answer only in a pending trip, before its date           | Pending                      |
| `TRP-5.5`  | Reject an accepted request                               | Pending                      |
| `TRP-6.1`  | Withdraw a request before the date of the trip           | Pending                      |
| `TRP-6.2`  | Request again after a withdrawal                         | Pending                      |
| `TRP-6.3`  | Notify the owner of the withdrawal                       | Pending                      |
| `TRP-8.1`  | Search for trips                                         | Pending                      |
| `TRP-8.2`  | Results near the origin and the destination, on that day | Pending                      |
| `TRP-8.3`  | The results exclude the trips of the user                | Pending                      |
| `TRP-8.4`  | The day is counted in the offset of the user             | Pending                      |
| `TRP-8.5`  | The results exclude the trips whose date has passed      | Pending                      |
| `TRP-8.6`  | The results exclude the trips with a request of the user | Pending                      |
| `TRP-8.7`  | The data of each result                                  | Pending                      |
| `TRP-8.8`  | The earliest trips are first                             | Pending                      |
| `TRP-8.9`  | Pages of at most 20 trips                                | Pending                      |
| `TRP-9.1`  | List the trips of a user                                 | Pending                      |
| `TRP-9.2`  | The data of each trip of the list                        | Pending                      |
| `TRP-9.3`  | The latest trips are first                               | Pending                      |
| `TRP-9.4`  | Pages of at most 20 trips                                | Pending                      |
| `TRP-10.1` | See a trip                                               | Pending                      |
| `TRP-10.2` | The data of the trip, its owner and its vehicle          | Pending                      |
| `TRP-10.3` | The owner sees the requests                              | Pending                      |
| `TRP-10.4` | Emails and license plate for the accepted requests       | Pending                      |
| `TRP-11.1` | List the requests of a user                              | Pending                      |
| `TRP-11.2` | The data of each trip of the list                        | Pending                      |
| `TRP-11.3` | The latest trips are first                               | Pending                      |
| `TRP-11.4` | Pages of at most 20 trips                                | Pending                      |
| `NOT-1.1`  | Notify the users of the changes of a trip                | Only `TRP-4.2`               |
| `NOT-1.2`  | Say what happened and to which trip                      | Without the names of places  |
| `NOT-1.3`  | Do not notify the user who makes the change              | Done                         |
| `NOT-1.4`  | Give the username of who requests or withdraws           | Pending                      |
| `NOT-2.2`  | Send by email                                            | Done                         |
| `NOT-2.3`  | A failed notification does not stop the change           | Done                         |

## After the MVP

The requirements that the MVP [does not need](specification.md#2-after-the-mvp).

| Id         | Requirement                                              | Status                       |
|------------|----------------------------------------------------------|------------------------------|
| `VEH-2.1`  | Update a vehicle                                         | Pending                      |
| `VEH-2.2`  | The new license plate is not used by another vehicle     | Pending                      |
| `VEH-2.3`  | No fewer seats than its pending trips                    | Pending                      |
| `VEH-2.4`  | The new values follow the rules of a new vehicle         | Pending                      |
| `VEH-3.1`  | Delete a vehicle                                         | Pending                      |
| `VEH-3.2`  | A vehicle with pending trips cannot be deleted           | Pending                      |
| `TRP-2.1`  | Update a pending trip before its date                    | Pending                      |
| `TRP-2.2`  | The new trip date is in the future                       | Pending                      |
| `TRP-2.3`  | Notify the users of the changes                          | Pending                      |
| `TRP-2.4`  | No fewer seats than the taken seats                      | Pending                      |
| `TRP-2.5`  | No more seats than the vehicle                           | Pending                      |
| `TRP-2.6`  | The new values follow the rules of a new trip            | Pending                      |
| `TRP-2.7`  | The price cannot change                                  | Pending                      |
| `TRP-7.1`  | Complete a trip 24 hours after its date                  | Pending                      |
| `TRP-7.2`  | No requests in a completed trip                          | Domain logic only            |
| `TRP-7.3`  | Reject the requests without an answer                    | Pending                      |
| `TRP-7.4`  | Notify the users that they can rate each other           | Pending                      |
| `TRP-10.5` | A completed trip without its deleted vehicle             | Pending                      |
| `NOT-1.5`  | Give the old and the new values of a change              | Pending                      |
| `NOT-1.6`  | Notify the changes and the end of a trip                 | Pending                      |
| `NOT-2.1`  | Send through each channel that is on                     | Pending                      |
| `NOT-3.1`  | See the notification preferences                         | Pending                      |
| `NOT-3.2`  | Turn each channel on or off                              | Pending                      |
| `NOT-3.3`  | Email is on by default                                   | Pending                      |
| `NOT-3.4`  | No notifications with every channel off                  | Pending                      |
| `RAT-1.1`  | Rate each other when the trip is completed               | Pending                      |
| `RAT-1.2`  | From 1 to 5 stars                                        | Pending                      |
| `RAT-1.3`  | One rating for each user and trip                        | Pending                      |
| `RAT-1.4`  | Rate until 14 days after the trip is completed           | Pending                      |
| `RAT-1.5`  | Hidden until both rate, or 14 days pass                  | Pending                      |
| `RAT-1.6`  | Show the average of the owner in the trip                | Pending                      |

## Differences from the specification

There are none now. Add here each point where the implementation differs from the specification.
