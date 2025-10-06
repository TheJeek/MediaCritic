/**
 * ReviewForm.tsx
 * Component for submitting a review.
 * @author Maximilian Stricker
 */
import {useAuth} from "@/context/AuthContext";
import type {NewReviewData} from "@/types/review.types";
import type {FC, FormEvent} from "react";
import {useState} from "react";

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

interface ReviewFormProps {
  onSubmit: (reviewData: NewReviewData) => Promise<void>;
  submitError?: string | null;
  loggedInUsername: string;
}

const ReviewForm: FC<ReviewFormProps> = ({
  onSubmit,
  submitError,
  loggedInUsername,
}) => {
  const [rating, setRating] = useState<number>(0);
  const [comment, setComment] = useState<string>("");
  const [formError, setFormError] = useState<string | null>(null);
  const {isAuthenticated} = useAuth();

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setFormError(null);

    if (!isAuthenticated) {
      setFormError("You must be logged in to submit a review.");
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

    try {
      await onSubmit(reviewData);
      setRating(0);
      setComment("");
    } catch (error) {
      console.error("Form submission failed internally:", error);
      if (!isAuthenticated) {
        setFormError("You must be logged in to submit a review.");
      } else {
        setFormError("An unexpected error occurred during submission.");
      }
    }
  };

  if (!isAuthenticated) {
    return (
      <div className="rounded-lg border bg-muted/50 p-4">
        <p className="text-muted-foreground">
          Please log in to submit a review.
        </p>
      </div>
    );
  }

  return (
    <form
      onSubmit={handleSubmit}
      className="mt-5 space-y-4 rounded-lg border bg-card p-6"
    >
      {submitError && <p className="text-destructive text-sm">{submitError}</p>}
      {formError && <p className="text-destructive text-sm">{formError}</p>}

      <div className="space-y-2">
        <Label htmlFor="rating">Rating</Label>
        <Select
          value={rating > 0 ? rating.toString() : undefined}
          onValueChange={value => setRating(Number.parseInt(value, 10))}
          required
        >
          <SelectTrigger id="rating">
            <SelectValue placeholder="Select a rating" />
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
        <Label htmlFor="comment">Comment</Label>
        <Textarea
          id="comment"
          value={comment}
          onChange={e => setComment(e.target.value)}
          required
          rows={4}
          placeholder="What did you think?"
          className="resize-y"
        />
      </div>

      <Button type="submit">Submit Review</Button>
    </form>
  );
};

export default ReviewForm;
