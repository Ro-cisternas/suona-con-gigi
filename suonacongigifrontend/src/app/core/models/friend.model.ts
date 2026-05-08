export interface Friend {
  id: number;
  username: string;
}

export interface FriendRequest {
  id: number;
  senderId: number;
  senderUsername: string;
  status: string;
}