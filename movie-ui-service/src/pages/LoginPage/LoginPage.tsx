/**
 * LoginPage.tsx
 * Component for user login functionality.
 * @author Maximilian Stricker
 */
import {useState} from "react";
import type {FC, FormEvent} from "react";
import {useAuth} from "../../context/AuthContext"; // Import useAuth
import {loginUser} from "../../services/UserService";

// Import shadcn/ui components
import {Button} from "../../components/ui/button";
import {Input} from "../../components/ui/input";
import {Label} from "../../components/ui/label";

/**
 * Props for the LoginPage component.
 */
interface LoginPageProps {
  /** Callback function that is called when login is successful (e.g., for navigation) */
  onLoginSuccess: (username: string) => void;
}

/**
 * LoginPage component provides a user authentication interface.
 * Allows users to log in with their username and password.
 */
const LoginPage: FC<LoginPageProps> = ({onLoginSuccess}) => {
  const [username, setUsername] = useState<string>("");
  const [password, setPassword] = useState<string>("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState<boolean>(false);
  const {login: contextLogin} = useAuth(); // Get login function from AuthContext

  /**
   * Handles the login form submission.
   * Attempts to authenticate the user with the provided credentials.
   *
   * @param event - The form submission event
   */
  const handleLogin = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const loginResponse = await loginUser({username, password});
      // Use contextLogin to update auth state with token and username
      contextLogin(loginResponse.token, loginResponse.username);
      onLoginSuccess(loginResponse.username); // Call original onLoginSuccess for other actions like navigation
    } catch (err) {
      if (err instanceof Error) {
        setError(err.message);
      } else if (typeof err === "string") {
        setError(err);
      } else {
        setError("An unknown error occurred");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-background">
      <div className="w-full max-w-md space-y-6 rounded-lg border bg-card p-8 text-card-foreground shadow-lg">
        <h1 className="text-center font-bold text-2xl">Login</h1>
        <form onSubmit={handleLogin} className="space-y-4">
          {error && (
            <p className="text-center text-destructive text-sm">{error}</p>
          )}
          <div className="space-y-2">
            <Label htmlFor="username">Username</Label>
            <Input
              type="text"
              id="username"
              value={username}
              onChange={e => setUsername(e.target.value)}
              required
              disabled={loading}
              placeholder="Enter your username"
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="password">Password</Label>
            <Input
              type="password"
              id="password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              required
              disabled={loading}
              placeholder="Enter your password"
            />
          </div>
          <Button type="submit" disabled={loading} className="w-full">
            {loading ? "Logging in..." : "Login"}
          </Button>
        </form>
      </div>
    </div>
  );
};

export default LoginPage;
