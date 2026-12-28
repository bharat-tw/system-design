export type ShortUrl = {
  code: string;
  longUrl: string;
  shortUrl: string;
  createdAt: string;
  clicks: number;
};

export type Analytics = {
  code: string;
  longUrl: string;
  clicks: number;
  createdAt: string;
};
