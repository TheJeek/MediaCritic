/**
 * skeleton.tsx
 * Component for displaying a skeleton.
 * @author shadcn
 */
import {cn} from "@/lib/utils";
import {ComponentProps} from "react";

function Skeleton({className, ...props}: ComponentProps<"div">) {
  return (
    <div
      data-slot="skeleton"
      className={cn("animate-pulse rounded-md bg-accent", className)}
      {...props}
    />
  );
}

export {Skeleton};
