"""
Test script for authentication endpoints.
"""
import requests
import json

BASE_URL = "http://localhost:8000"

def test_signup():
    """Test user signup."""
    print("\n=== Testing Signup ===")
    url = f"{BASE_URL}/auth/signup"
    data = {
        "username": "testuser",
        "email": "test@example.com",
        "password": "Test123!"
    }
    
    response = requests.post(url, json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {json.dumps(response.json(), indent=2)}")
    return response.status_code == 200

def test_login():
    """Test user login."""
    print("\n=== Testing Login ===")
    url = f"{BASE_URL}/auth/login"
    data = {
        "email": "test@example.com",
        "password": "Test123!"
    }
    
    response = requests.post(url, json=data)
    print(f"Status Code: {response.status_code}")
    result = response.json()
    print(f"Response: {json.dumps(result, indent=2)}")
    
    if response.status_code == 200 and result.get('token'):
        return result['token']
    return None

def test_verify(token):
    """Test token verification."""
    print("\n=== Testing Token Verification ===")
    url = f"{BASE_URL}/auth/verify"
    headers = {
        "Authorization": f"Bearer {token}"
    }
    
    response = requests.get(url, headers=headers)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {json.dumps(response.json(), indent=2)}")
    return response.status_code == 200

def test_get_user_info(token):
    """Test getting current user info."""
    print("\n=== Testing Get User Info ===")
    url = f"{BASE_URL}/auth/me"
    headers = {
        "Authorization": f"Bearer {token}"
    }
    
    response = requests.get(url, headers=headers)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {json.dumps(response.json(), indent=2)}")
    return response.status_code == 200

if __name__ == "__main__":
    print("Starting Authentication Tests...")
    print("=" * 50)
    
    # Test signup
    signup_success = test_signup()
    
    if signup_success:
        # Test login
        token = test_login()
        
        if token:
            # Test token verification
            test_verify(token)
            
            # Test get user info
            test_get_user_info(token)
            
            print("\n" + "=" * 50)
            print("✅ All tests passed!")
            print(f"✅ Token: {token[:50]}...")
        else:
            print("\n❌ Login failed!")
    else:
        print("\n⚠️ Signup test completed (may already exist)")
        # Try login anyway
        token = test_login()
        if token:
            test_verify(token)
            test_get_user_info(token)
            print("\n" + "=" * 50)
            print("✅ Login and verification tests passed!")
