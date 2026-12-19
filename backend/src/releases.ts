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
    versionCode: 2,
    versionName: '1.1.0',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.1.0/RUBINA-KITCHEN-Customer.apk',
    sha256: '',
    notes: 'Bug fixes and improvements',
  },
  kitchen: {
    versionCode: 2,
    versionName: '1.1.0',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.1.0/RUBINA-KITCHEN-Partner.apk',
    sha256: '',
    notes: 'Bug fixes and improvements',
  },
};
