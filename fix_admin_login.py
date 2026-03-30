import mysql.connector
import os
import sys
from passlib.context import CryptContext

# Add backend to path to import database config
sys.path.append(os.path.join(os.getcwd(), 'backend'))

try:
    from database import DB_USER, DB_PASSWORD, DB_HOST, DB_PORT, DB_NAME
    print(f"Connecting to database {DB_NAME} on {DB_HOST}:{DB_PORT}...")
    
    # Database connection
    conn = mysql.connector.connect(
        user=DB_USER,
        password=DB_PASSWORD,
        host=DB_HOST,
        port=int(DB_PORT),
        database=DB_NAME
    )
    cursor = conn.cursor()

    # Password hashing setup
    pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")
    new_hash = pwd_context.hash("password123")

    # Update the malformed hash for admin@example.com
    sql = "UPDATE users SET password_hash = %s WHERE email = %s"
    cursor.execute(sql, (new_hash, "admin@example.com"))
    
    if cursor.rowcount > 0:
        conn.commit()
        print(f"SUCCESS: Updated password for admin@example.com")
        print(f"New Hash: {new_hash}")
    else:
        # If user doesn't exist, insert them properly
        print("User admin@example.com not found. Creating new admin user...")
        sql_insert = "INSERT INTO users (name, email, password_hash) VALUES (%s, %s, %s)"
        cursor.execute(sql_insert, ("Admin User", "admin@example.com", new_hash))
        conn.commit()
        print("SUCCESS: Created admin@example.com with correct hash.")

    cursor.close()
    conn.close()

except Exception as e:
    print(f"ERROR: {e}")
    import traceback
    traceback.print_exc()
