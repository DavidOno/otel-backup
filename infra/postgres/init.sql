-- One database per service, as each service owns its data.
create user orders with password 'orders';
create database orders owner orders;

create user inventory with password 'inventory';
create database inventory owner inventory;

create user fulfillment with password 'fulfillment';
create database fulfillment owner fulfillment;
