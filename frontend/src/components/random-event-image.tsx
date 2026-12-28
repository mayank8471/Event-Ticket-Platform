import { getEventImageSrc } from "@/lib/event-utils";

interface RandomEventImageProps {
  seed?: string;
  alt?: string;
  className?: string;
}

const RandomEventImage: React.FC<RandomEventImageProps> = ({
  seed,
  alt = "Event cover",
  className = "w-full h-full object-cover",
}) => {
  const imageSrc = getEventImageSrc(seed);

  return <img src={imageSrc} alt={alt} className={className} />;
};

export default RandomEventImage;
