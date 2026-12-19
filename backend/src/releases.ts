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
    sha256: 'b68191e7a3f499efcd0955ef9da1fdc06ad5b99c7f8971a89d755b05a43a1c90',
    sizeBytes: 15777733,
    notes: 'Bug fixes and improvements',
  },
  kitchen: {
    versionCode: 2,
    versionName: '1.1.0',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.1.0/RUBINA-KITCHEN-Partner.apk',
    sha256: '5b09489117aebb599b166ddcbedc10ec6c6a12e94a91442c998053132bbfc876',
    sizeBytes: 14024773,
    notes: 'Bug fixes and improvements',
  },
};
