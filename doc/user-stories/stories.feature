
Feature: User Registration

Scenario: Successful user registration
  Given a visitor provides valid username, email, and password
  When the visitor submits the registration form
  Then the system creates a new user account
  And the system sends a confirmation email

Scenario: Registration with existing email
  Given a visitor provides an email that is already registered
  When they submit the form
  Then the system rejects the registration
  And shows "Email already in use"


Feature: User Authentication


Scenario: Successful login
  Given a registered user with verified credentials
  When they enter their email and password
  Then the system grants access to their dashboard

Scenario: Login with invalid password
  Given a registered user
  When they enter an incorrect password
  Then the system denies access
  And displays "Invalid credentials"
  
Feature: Delivery Request Creation


Scenario: Create a valid delivery request
  Given a logged-in user
  When they enter pickup and destination addresses, weight, and delivery time
  Then the system validates the data
  And estimates price and ETA
  And saves the delivery request with status "PendingPayment"

Scenario: Create delivery outside coverage area
  Given a logged-in user
  When they enter a destination outside service range
  Then the system displays "Location not supported"


Feature: Payment Authorization


Scenario: Successful payment
  Given a user with a pending delivery
  When they confirm the payment
  Then the Payment Service authorizes it
  And the delivery status becomes "Scheduled"

Scenario: Payment failure
  Given a user with a pending delivery
  When the payment authorization fails
  Then the system sets the status to "PendingPayment"
  And notifies the user



Feature: Drone Assignment


Scenario: Drone available
  Given a delivery with status "Scheduled"
  When the Drone Manager selects an available drone
  Then the system assigns it
  And emits a "DroneAssigned" event

Scenario: No available drone
  Given a delivery with status "Scheduled"
  When no drone is available
  Then the system sets the status to "WaitingForDrone"


Feature: Delivery Start


Scenario: Successful delivery start
  Given a delivery with a drone assigned
  When the drone takes off
  Then the system updates the delivery status to "InProgress"
  And notifies the user

Scenario: Drone unable to start
  Given a delivery ready to start
  When the drone fails to take off
  Then the system sets status "Error"
  And alerts the Drone Manager



Feature: Real-time Tracking


Scenario: User tracks ongoing delivery
  Given a delivery in progress
  When the user opens the tracking interface
  Then the system displays the drone’s live position and ETA



Feature: Delivery Completion


Scenario: Successful delivery
  Given a drone arrives at destination
  When the package is delivered
  Then the system sets the delivery status to "Completed"
  And notifies the user

Scenario: Delivery failure
  Given a drone fails mid-delivery
  When the package is not delivered
  Then the system sets status "Failed"
  And triggers a refund
  
Feature: Refund Processing


Scenario: Automatic refund on failed delivery
  Given a delivery marked "Failed"
  When the system requests a refund
  Then the Payment Service processes it
  And the user receives confirmation


Feature: Drone Maintenance Management


Scenario: Schedule maintenance for drone
  Given a drone flagged for maintenance
  When the Maintenance Operator schedules a repair
  Then the Drone Manager marks it "UnderMaintenance"
  And the drone becomes unavailable for delivery
