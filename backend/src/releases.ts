export interface AppRelease {
  versionCode: number;
  versionName: string;
  apkUrl: string;
  sha256: string;
  sizeBytes?: number;
  notes?: string;
}

export const APP_RELEASES: Record<'customer' | 'kitchen', AppRelease> = {
  customer: {
    versionCode: 5,
    versionName: '1.2.2',
    apkUrl:
      'https://rubina-kitchen-api.rubina-kitchen-98iam.workers.dev/downloads/RUBINA-KITCHEN-Customer.apk',
    sha256: 'c12b3a9aac04fe89a61a82b8a9a1813e929da0bd8b0a3b3001c2cd35dcd4df24',
    sizeBytes: 16321161,
    notes: 'Fixed pending/accepted order tracking messages and switched updates to fast Cloudflare downloads.',
  },
  kitchen: {
    versionCode: 5,
    versionName: '1.2.2',
    apkUrl:
      'https://rubina-kitchen-api.rubina-kitchen-98iam.workers.dev/downloads/RUBINA-KITCHEN-Partner.apk',
    sha256: 'b9f92b907b28b4b761bb18af69aee6b939dee10f90f986fbcf8e6a0baa9ec1ad',
    sizeBytes: 14551905,
    notes: 'Live GPS now runs as a foreground service so tracking stays active in Google Maps, plus fast Cloudflare updates.',
  },
};
