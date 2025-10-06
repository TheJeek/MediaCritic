/**
 * ReviewList.tsx
 * Component for displaying a list of reviews.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import type {Review} from "@/types";
import type {FC} from "react";

interface ReviewListProps {
  reviews: Review[];
}

const ReviewList: FC<ReviewListProps> = ({reviews}) => {
  if (!reviews || reviews.length === 0) {
    return (
      <p className="mt-4 text-muted-foreground italic">
        No reviews yet. Be the first!
      </p>
    );
  }

  return (
    <div className="mt-5 space-y-6">
      {reviews.map(review => (
        <div
          key={review.id}
          className="border-border border-b pb-4 last:border-b-0"
        >
          <p className="mb-1 font-semibold text-lg">
            {review.username}{" "}
            <span className="font-normal text-muted-foreground">
              rated it:{" "}
            </span>
            {review.rating}/10
          </p>
          <p className="mb-1 text-foreground">{review.comment}</p>
          <p className="text-muted-foreground text-sm">
            Reviewed on: {new Date(review.createdAt).toLocaleDateString()}
            {review.updatedAt && review.updatedAt !== review.createdAt && (
              <span>
                {" • "}Updated:{" "}
                {new Date(review.updatedAt).toLocaleDateString()}
              </span>
            )}
          </p>
        </div>
      ))}
    </div>
  );
};

export default ReviewList;
