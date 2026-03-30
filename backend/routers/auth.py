from fastapi import APIRouter, Depends, HTTPException, status, Form, File, UploadFile
from sqlalchemy.orm import Session
from database import get_db
import models
import os
import shutil
from pydantic import BaseModel, EmailStr
from typing import Optional, List
from passlib.context import CryptContext
import random
import datetime
from services.email_service import send_otp_email

# Try to import from parent or same level
try:
    from auth import create_access_token, get_current_user
except ImportError:
    import sys
    sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    from auth import create_access_token, get_current_user

router = APIRouter(prefix="/auth", tags=["auth"])

pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")

# Request Models
class UserCreate(BaseModel):
    name: str
    email: EmailStr
    password: str

    @validator('password')
    def validate_password(cls, v):
        if len(v) > 72:
            raise ValueError('Password cannot be longer than 72 characters')
        return v

class UserLogin(BaseModel):
    email: EmailStr
    password: str

    @validator('password')
    def validate_password(cls, v):
        if len(v) > 72:
            raise ValueError('Password cannot be longer than 72 characters')
        return v

class ForgotPasswordRequest(BaseModel):
    email: EmailStr

class VerifyOTPRequest(BaseModel):
    email: EmailStr
    otp: str

class ResetPasswordRequest(BaseModel):
    email: EmailStr
    otp: str
    new_password: str

# Unused: UpdateProfileRequest (moved to Form fields)

# Routes
@router.post("/register")
async def register(user: UserCreate, db: Session = Depends(get_db)):
    db_user = db.query(models.User).filter(models.User.email == user.email).first()
    if db_user:
        raise HTTPException(status_code=400, detail="Email already registered")
    
    hashed_password = pwd_context.hash(user.password)
    new_user = models.User(name=user.name, email=user.email, password_hash=hashed_password)
    db.add(new_user)
    db.commit()
    db.refresh(new_user)
    
    # Create token for immediate login
    token_data = {"user_id": new_user.id, "email": new_user.email}
    token = create_access_token(token_data)
    
    return {
        "status": "success",
        "message": "User registered successfully",
        "token": token,
        "user": {
            "id": new_user.id,
            "name": new_user.name,
            "email": new_user.email,
            "institution": new_user.institution,
            "department": new_user.department
        }
    }

@router.post("/login")
async def login(user: UserLogin, db: Session = Depends(get_db)):
    db_user = db.query(models.User).filter(models.User.email == user.email).first()
    
    if not db_user:
        raise HTTPException(status_code=401, detail="Invalid credentials")
        
    if not pwd_context.verify(user.password, db_user.password_hash):
        raise HTTPException(status_code=401, detail="Invalid credentials")
    
    # Generate token
    token_data = {"user_id": db_user.id, "email": db_user.email}
    token = create_access_token(token_data)
    
    return {
        "status": "success",
        "message": "Login successful",
        "token": token,
        "user": {
            "id": db_user.id,
            "name": db_user.name,
            "email": db_user.email,
            "institution": db_user.institution,
            "department": db_user.department
        }
    }

@router.get("/profile")
async def get_profile(current_user: dict = Depends(get_current_user), db: Session = Depends(get_db)):
    user_id = current_user.get("user_id")
    db_user = db.query(models.User).filter(models.User.id == user_id).first()
    
    if not db_user:
        raise HTTPException(status_code=404, detail="User not found")
        
    return {
        "status": "success",
        "user": {
            "id": db_user.id,
            "name": db_user.name,
            "email": db_user.email,
            "phone": db_user.phone,
            "institution": db_user.institution,
            "department": db_user.department,
            "profile_image": db_user.profile_image
        }
    }

@router.post("/update-profile")
async def update_profile(
    first_name: str = Form(...),
    email: Optional[str] = Form(None), # Optional because we identify via token
    phone: Optional[str] = Form(""),
    institution: Optional[str] = Form(""),
    department: Optional[str] = Form(""),
    profile_image: Optional[UploadFile] = File(None),
    current_user: dict = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    try:
        user_id = current_user.get("user_id")
        img_info = "Status: Initiated"
        
        # PERSISTENT LOGGING
        BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
        log_file = os.path.join(BASE_DIR, "debug_log.txt")
        with open(log_file, "a") as lf:
            lf.write(f"\n[{datetime.datetime.now()}] Update for user {user_id}\n")
            
        print(f"DEBUG: update_profile called for user_id: {user_id}")
        
        db_user = db.query(models.User).filter(models.User.id == user_id).first()
        if not db_user:
            raise HTTPException(status_code=404, detail="User not found")
        
        # Update text fields
        db_user.name = (first_name or "").strip().strip('"')
        db_user.phone = (phone or "").strip().strip('"')
        db_user.institution = (institution or "").strip().strip('"')
        db_user.department = (department or "").strip().strip('"')
        
        # Handle optional image upload
        if profile_image and profile_image.filename:
            img_info = f"Received image: {profile_image.filename}"
            try:
                # Determine absolute paths
                BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
                upload_dir = os.path.join(BASE_DIR, "static", "profiles")
                os.makedirs(upload_dir, exist_ok=True)
                
                # Unique timestamped filename
                file_extension = os.path.splitext(profile_image.filename)[1]
                timestamp = datetime.datetime.now().strftime("%Y%m%d_%H%M%S")
                filename = f"profile_{db_user.id}_{timestamp}{file_extension}"
                file_path = os.path.join(upload_dir, filename)
                
                with open(log_file, "a") as lf:
                    lf.write(f"Saving image to: {file_path}\n")
                content = await profile_image.read()
                if len(content) > 0:
                    with open(file_path, "wb") as f:
                        f.write(content)
                    
                    if os.path.exists(file_path):
                        db_user.profile_image = f"profiles/{filename}"
                        img_info += f" | Saved to: {filename}"
                    else:
                        img_info += " | WRITE FAILED"
                else:
                    img_info += " | EMPTY CONTENT"
            except Exception as e:
                img_info += f" | SAVE ERROR: {str(e)}"
            finally:
                await profile_image.close()
        else:
            img_info = "No image received in request"
        
        db.commit()
        db.refresh(db_user)
        
        return {
            "status": "success",
            "message": f"Profile sync successful | {img_info}",
            "user": {
                "id": db_user.id,
                "name": db_user.name,
                "email": db_user.email,
                "phone": db_user.phone,
                "department": db_user.department,
                "institution": db_user.institution,
                "profile_image": db_user.profile_image
            }
        }
    except Exception as e:
        import traceback
        return {
            "status": "error",
            "message": f"DIAGNOSTIC_FAILURE: {str(e)}",
            "traceback": traceback.format_exc()
        }

@router.post("/forgot-password")
async def forgot_password(req: ForgotPasswordRequest, db: Session = Depends(get_db)):
    db_user = db.query(models.User).filter(models.User.email == req.email).first()
    if not db_user:
        raise HTTPException(status_code=404, detail="User not found")
    
    otp = str(random.randint(100000, 999999))
    db_user.reset_otp = otp
    db_user.otp_expiry = datetime.datetime.utcnow() + datetime.timedelta(minutes=10)
    db.commit()
    
    # Send actual email via SMTP
    email_success = send_otp_email(req.email, otp)
    
    return {
        "status": "success",
        "message": "OTP sent to email",
        "otp": otp 
    }

@router.post("/verify-otp")
async def verify_otp(req: VerifyOTPRequest, db: Session = Depends(get_db)):
    db_user = db.query(models.User).filter(models.User.email == req.email).first()
    if not db_user:
        raise HTTPException(status_code=404, detail="User not found")
    
    if db_user.reset_otp != req.otp:
        raise HTTPException(status_code=400, detail="Invalid OTP")
    
    if datetime.datetime.utcnow() > db_user.otp_expiry:
        raise HTTPException(status_code=400, detail="OTP expired")
    
    return {
        "status": "success",
        "message": "OTP verified"
    }

@router.post("/reset-password")
async def reset_password(req: ResetPasswordRequest, db: Session = Depends(get_db)):
    db_user = db.query(models.User).filter(models.User.email == req.email).first()
    if not db_user:
        raise HTTPException(status_code=404, detail="User not found")
    
    if db_user.reset_otp != req.otp:
        raise HTTPException(status_code=400, detail="Invalid OTP")
    
    if datetime.datetime.utcnow() > db_user.otp_expiry:
        raise HTTPException(status_code=400, detail="OTP expired")
    
    db_user.password_hash = pwd_context.hash(req.new_password)
    db_user.reset_otp = None 
    db_user.otp_expiry = None
    db.commit()
    
    return {
        "status": "success",
        "message": "Password reset successfully"
    }
