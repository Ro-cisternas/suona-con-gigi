export interface LoginRequest { 
    username: string; 
    password: string; 
}

export interface RegisterRequest { 
    username: string; 
    email:    string; 
    password: string; 
    profilePictureUrl?: string;
}

export interface AuthResponse {
  token:    string;
  username: string;
  role:     string;
  profilePictureUrl?: string;
  lastSeen?: string;
}