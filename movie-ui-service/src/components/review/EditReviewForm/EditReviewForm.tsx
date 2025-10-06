/**
 * EditReviewForm.tsx
 * Component for editing a review.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import {useAuth} from "@/context/AuthContext";
import type {FC, FormEvent} from "react";
import {useEffect, useState} from "react";

import {Button} from "@/components/ui/button";
import {Label} from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {Textarea} from "@/components/ui/textarea";
import {NewReviewData} from "@/types/review.types";
import {Review} from "@/types";

interface EditReviewFormProps {
  initialReview: Review;
  onSubmit: (reviewData: NewReviewData) => Promise<void>;
  onCancel: () => void;
  submitError?: string | null;
  loggedInUsername: string;
}

const EditReviewForm: FC<EditReviewFormProps> = ({
  initialReview,
  onSubmit,
  onCancel,
  submitError,
  loggedInUsername,
}) => {
  const [rating, setRating] = useState<number>(initialReview.rating);
  const [comment, setComment] = useState<string>(initialReview.comment);
  const [formError, setFormError] = useState<string | null>(null);
  const [loading, setLoading] = useState<boolean>(false);
  const {isAuthenticated} = useAuth();

  useEffect(() => {
    setRating(initialReview.rating);
    setComment(initialReview.comment);
  }, [initialReview]);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setFormError(null);

    if (!isAuthenticated) {
      setFormError("You must be logged in to update a review.");
      return;
    }

    if (rating < 1 || rating > 10) {
      setFormError("Please select a rating between 1 and 10.");
      return;
    }
    if (!comment.trim()) {
      setFormError("Please enter a comment.");
      return;
    }

    const reviewData: NewReviewData = {
      rating,
      comment,
      username: loggedInUsername,
    };

    setLoading(true);
    try {
      await onSubmit(reviewData);
    } catch (error) {
      console.error("Form submission failed internally:", error);
      setFormError("An unexpected error occurred during update.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="mt-5 space-y-4 rounded-lg border bg-card p-6"
    >
      {submitError && <p className="text-destructive text-sm">{submitError}</p>}
      {formError && <p className="text-destructive text-sm">{formError}</p>}

      <div className="space-y-2">
        <Label htmlFor="edit-rating">Rating</Label>
        <Select
          value={rating.toString()}
          onValueChange={value => setRating(Number.parseInt(value, 10))}
          required
        >
          <SelectTrigger id="edit-rating">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="1">1 Star</SelectItem>
            <SelectItem value="2">2 Stars</SelectItem>
            <SelectItem value="3">3 Stars</SelectItem>
            <SelectItem value="4">4 Stars</SelectItem>
            <SelectItem value="5">5 Stars</SelectItem>
            <SelectItem value="6">6 Stars</SelectItem>
            <SelectItem value="7">7 Stars</SelectItem>
            <SelectItem value="8">8 Stars</SelectItem>
            <SelectItem value="9">9 Stars</SelectItem>
            <SelectItem value="10">10 Stars</SelectItem>
          </SelectContent>
        </Select>
      </div>

      <div className="space-y-2">
        <Label htmlFor="edit-comment">Comment</Label>
        <Textarea
          id="edit-comment"
          value={comment}
          onChange={e => setComment(e.target.value)}
          required
          rows={4}
          placeholder="What did you think?"
          className="resize-y"
        />
      </div>

      <div className="flex gap-2">
        <Button type="submit" disabled={loading}>
          {loading ? "Updating..." : "Update Review"}
        </Button>
        <Button type="button" variant="outline" onClick={onCancel}>
          Cancel
        </Button>
      </div>
    </form>
  );
};

export default EditReviewForm;
