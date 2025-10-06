/**
 * UserDropdown.tsx
 * Dropdown menu component for user account actions and navigation.
 * @author Maximilian Stricker
 */
import {Button} from "@/components/ui/button";
import {ChevronDown, LogOut, Settings, User} from "lucide-react";
import React, {useState, useRef, useEffect} from "react";
import {Link} from "react-router-dom";

interface UserDropdownProps {
  username: string;
  onLogout: () => void;
}

const UserDropdown: React.FC<UserDropdownProps> = ({username, onLogout}) => {
  const [isOpen, setIsOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);

  // Close dropdown when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        dropdownRef.current &&
        !dropdownRef.current.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  const closeDropdown = () => setIsOpen(false);

  const handleLogout = () => {
    closeDropdown();
    onLogout();
  };

  return (
    <div className="relative" ref={dropdownRef}>
      {/* Avatar Button */}
      <Button
        variant="ghost"
        size="sm"
        onClick={() => setIsOpen(!isOpen)}
        className="flex h-9 items-center gap-2 px-2"
      >
        <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary font-semibold text-primary-foreground text-sm">
          {username.charAt(0).toUpperCase()}
        </div>
        <span className="hidden max-w-24 truncate font-medium text-sm sm:inline">
          {username}
        </span>
        <ChevronDown
          className={`h-4 w-4 transition-transform ${isOpen ? "rotate-180" : ""}`}
        />
      </Button>

      {/* Dropdown Menu */}
      {isOpen && (
        <div className="absolute right-0 z-50 mt-2 w-48 rounded-md border border-border bg-popover shadow-lg">
          <div className="py-1">
            {/* User Info Header */}
            <div className="border-border border-b px-3 py-2">
              <p className="font-medium text-sm">{username}</p>
              <p className="text-muted-foreground text-xs">Signed in</p>
            </div>

            {/* Profile Link */}
            <Link
              to={`/profile/${username}`}
              onClick={closeDropdown}
              className="flex cursor-pointer items-center gap-2 px-3 py-2 text-sm hover:bg-accent hover:text-accent-foreground"
            >
              <User className="h-4 w-4" />
              View Profile
            </Link>

            {/* Settings Link (for future implementation) */}
            <button
              onClick={closeDropdown}
              className="flex w-full cursor-pointer items-center gap-2 px-3 py-2 text-sm hover:bg-accent hover:text-accent-foreground"
              disabled
            >
              <Settings className="h-4 w-4" />
              Settings
              <span className="ml-auto text-muted-foreground text-xs">
                (Soon)
              </span>
            </button>

            {/* Divider */}
            <div className="my-1 border-border border-t" />

            {/* Logout */}
            <button
              onClick={handleLogout}
              className="flex w-full cursor-pointer items-center gap-2 px-3 py-2 text-red-600 text-sm hover:bg-accent hover:text-accent-foreground hover:text-red-600"
            >
              <LogOut className="h-4 w-4" />
              Sign Out
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default UserDropdown;
