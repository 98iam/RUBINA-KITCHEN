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
    sha256: '37dcc5cb247adb6d00e8c9472967efd5ad61838662894e0028d79f9f7ed6030a',
    sizeBytes: 15777733,
    notes: 'Bug fixes and improvements',
  },
  kitchen: {
    versionCode: 2,
    versionName: '1.1.0',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.1.0/RUBINA-KITCHEN-Partner.apk',
    sha256: '4e3cd3810580c693e268091581e3d11c6813ea1b562dbb265dfb76da21ba5d21',
    sizeBytes: 14024773,
    notes: 'Bug fixes and improvements',
  },
};
