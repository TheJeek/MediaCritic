/**
 * BackButton.tsx
 * Component for a back button that navigates to the previous page.
 * @author Jonas Lanz
 */
import {ArrowLeft} from "lucide-react";
import type {FC} from "react";
import {useNavigate} from "react-router-dom";

const BackButton: FC = () => {
  const navigate = useNavigate();

  return (
    <button
      onClick={() => navigate(-1)}
      className="flex items-center rounded bg-gray-200 px-3 py-2 text-black transition hover:bg-gray-300"
    >
      <ArrowLeft className="mr-2" />
    </button>
  );
};

export default BackButton;
