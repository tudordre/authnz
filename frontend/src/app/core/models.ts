export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  username?: string;
  email?: string;
  roles: string[];
}

export interface ActionResponse {
  message: string;
}

export interface ErrorResponse {
  message: string;
}
