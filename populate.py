import psycopg2
from psycopg2 import Error

# Database connection parameters
db_params = {
    "host": "localhost",
    "port": "5432",
    "database": "bijulidb",
    "user": "psi",
    "password": "1234"
}

# SQL statements
sql_statements = [
    """
    INSERT INTO ampere_rating (id, ampere_rating)
    VALUES 
        (1, '5A'),
        (2, '15A'),
        (3, '30A');
    """,
    """
    INSERT INTO customer_type (id, customer_type_name)
    VALUES 
        (1, 'Residential'),
        (2, 'Commercial'),
        (3, 'Industrial');
    """,
    """
    INSERT INTO setup_charge (id, name) 
    VALUES 
        (1, 'CustomerRegistration'),
        (2, 'MeterChange'),
        (3, 'MeterThausari'),
        (4, 'MeterNamsari');
    """,
    """
    INSERT INTO setup_subcharge (id, name, amount, customer_type, ampere_rating_id, setup_charge_id)
    VALUES 
    -- Residential, 5A
    (1, 'Registration Fee - Residential 5A', 500.00, 1, 1, 1),
    (2, 'Meter Connection Fee - Residential 5A', 300.00, 1, 1, 1),
    (3, 'Technical Fee - Residential 5A', 200.00, 1, 1, 1),

    -- Residential, 15A
    (4, 'Registration Fee - Residential 15A', 750.00, 1, 2, 1),
    (5, 'Meter Connection Fee - Residential 15A', 450.00, 1, 2, 1),
    (6, 'Technical Fee - Residential 15A', 300.00, 1, 2, 1),

    -- Residential, 30A
    (7, 'Registration Fee - Residential 30A', 1000.00, 1, 3, 1),
    (8, 'Meter Connection Fee - Residential 30A', 600.00, 1, 3, 1),
    (9, 'Technical Fee - Residential 30A', 400.00, 1, 3, 1),

    -- Commercial, 5A
    (10, 'Registration Fee - Commercial 5A', 800.00, 2, 1, 1),
    (11, 'Meter Connection Fee - Commercial 5A', 400.00, 2, 1, 1),
    (12, 'Technical Fee - Commercial 5A', 300.00, 2, 1, 1),

    -- Commercial, 15A
    (13, 'Registration Fee - Commercial 15A', 1200.00, 2, 2, 1),
    (14, 'Meter Connection Fee - Commercial 15A', 600.00, 2, 2, 1),
    (15, 'Technical Fee - Commercial 15A', 450.00, 2, 2, 1),

    -- Commercial, 30A
    (16, 'Registration Fee - Commercial 30A', 1500.00, 2, 3, 1),
    (17, 'Meter Connection Fee - Commercial 30A', 800.00, 2, 3, 1),
    (18, 'Technical Fee - Commercial 30A', 600.00, 2, 3, 1),

    -- Industrial, 5A
    (19, 'Registration Fee - Industrial 5A', 1000.00, 3, 1, 1),
    (20, 'Meter Connection Fee - Industrial 5A', 500.00, 3, 1, 1),
    (21, 'Technical Fee - Industrial 5A', 400.00, 3, 1, 1),

    -- Industrial, 15A
    (22, 'Registration Fee - Industrial 15A', 1500.00, 3, 2, 1),
    (23, 'Meter Connection Fee - Industrial 15A', 750.00, 3, 2, 1),
    (24, 'Technical Fee - Industrial 15A', 600.00, 3, 2, 1),

    -- Industrial, 30A
    (25, 'Registration Fee - Industrial 30A', 2000.00, 3, 3, 1),
    (26, 'Meter Connection Fee - Industrial 30A', 1000.00, 3, 3, 1),
    (27, 'Technical Fee - Industrial 30A', 800.00, 3, 3, 1);
    """,
    """
    INSERT INTO rate (rate_type, value, min_threshold, max_threshold, customer_type, ampere_rating_id)
    VALUES 
        ('UNIT_CONSUMPTION', 2.50, 0, 100, 1, 1),
        ('UNIT_CONSUMPTION', 3.00, 101, 200, 1, 1),
        ('UNIT_CONSUMPTION', 4.00, 201, NULL, 1, 1),
        ('UNIT_CONSUMPTION', 2.75, 0, 150, 1, 2),
        ('UNIT_CONSUMPTION', 3.25, 151, 300, 1, 2),
        ('UNIT_CONSUMPTION', 4.50, 301, NULL, 1, 2),
        ('UNIT_CONSUMPTION', 3.00, 0, 200, 2, 2),
        ('UNIT_CONSUMPTION', 4.00, 201, 500, 2, 2),
        ('UNIT_CONSUMPTION', 5.00, 501, NULL, 2, 2);
    """,
    """
    INSERT INTO rate (rate_type, value, min_threshold, max_threshold, customer_type, ampere_rating_id)
    VALUES 
        ('PENALTY', 0.50, 2, NULL, 1, 1),
        ('PENALTY', 0.75, 2, NULL, 1, 2),
        ('PENALTY', 1, 2, NULL, 2, 2);
    """
]

def execute_sql_scripts():
    connection = None
    cursor = None
    try:
        # Establish connection to the database
        connection = psycopg2.connect(**db_params)
        cursor = connection.cursor()

        # Execute each SQL statement
        for sql in sql_statements:
            print(f"Executing: {sql.strip()[:50]}...")  # Print first 50 chars for reference
            cursor.execute(sql)
            connection.commit()
            print("Statement executed successfully.")

        print("All SQL statements executed successfully.")

    except Error as e:
        print(f"Error occurred: {e}")
        if connection:
            connection.rollback()  # Rollback on error

    finally:
        # Close cursor and connection
        if cursor:
            cursor.close()
        if connection:
            connection.close()
            print("Database connection closed.")

if __name__ == "__main__":
    execute_sql_scripts()