from sqlalchemy import create_engine
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
import os

# XAMPP MySQL Settings
DB_USER = os.environ.get('DB_USER', 'root')
DB_PASSWORD = os.environ.get('DB_PASSWORD', '')
DB_HOST = os.environ.get('DB_HOST', 'localhost')
DB_PORT = os.environ.get('DB_PORT', '3307')
DB_NAME = "eeg_pro_db"

# Using mysqlconnector as it's already in requirements
SQLALCHEMY_DATABASE_URL = f"mysql+mysqlconnector://{DB_USER}:{DB_PASSWORD}@{DB_HOST}:{DB_PORT}/{DB_NAME}"

# Create engine (mysql+mysqlconnector)
engine = create_engine(
    SQLALCHEMY_DATABASE_URL,
    pool_pre_ping=True
)

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

Base = declarative_base()

# Dependency to get DB session
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

def init_db():
    import models
    # Create database if not exists using a raw connection
    import mysql.connector
    try:
        conn = mysql.connector.connect(
            user=DB_USER,
            password=DB_PASSWORD,
            host=DB_HOST,
            port=int(DB_PORT)
        )
        cursor = conn.cursor()
        cursor.execute(f"CREATE DATABASE IF NOT EXISTS {DB_NAME}")
        
        # Connect to the db and check for missing columns
        cursor.execute(f"USE {DB_NAME}")
        cursor.execute("SHOW TABLES LIKE 'users'")
        if cursor.fetchone():
            cursor.execute("SHOW COLUMNS FROM users")
            columns = [col[0].lower() for col in cursor.fetchall()]
            if 'phone' not in columns:
                cursor.execute("ALTER TABLE users ADD COLUMN phone VARCHAR(20)")
            if 'institution' not in columns:
                cursor.execute("ALTER TABLE users ADD COLUMN institution VARCHAR(255)")
            if 'department' not in columns:
                cursor.execute("ALTER TABLE users ADD COLUMN department VARCHAR(255)")
            if 'profile_image' not in columns:
                cursor.execute("ALTER TABLE users ADD COLUMN profile_image VARCHAR(255)")
            if 'reset_otp' not in columns:
                cursor.execute("ALTER TABLE users ADD COLUMN reset_otp VARCHAR(6)")
            if 'otp_expiry' not in columns:
                cursor.execute("ALTER TABLE users ADD COLUMN otp_expiry DATETIME")
        
        cursor.close()
        conn.close()
    except Exception as e:
        print(f"Error initializing/updating database: {e}")

    # Create tables (Base.metadata only creates if they DON'T exist)
    Base.metadata.create_all(bind=engine)
