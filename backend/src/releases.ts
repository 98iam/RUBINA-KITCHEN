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
    versionCode: 3,
    versionName: '1.2.0',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.2.0/RUBINA-KITCHEN-Customer.apk',
    sha256: '10026dc7c1635b3c32c57767155b1a56289dfaaad801f7b1bf69b29094df4784',
    sizeBytes: 16304777,
    notes: 'New Monochrome Editorial UI (light & dark mode), updated typography, and visual polish.',
  },
  kitchen: {
    versionCode: 3,
    versionName: '1.2.0',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.2.0/RUBINA-KITCHEN-Partner.apk',
    sha256: 'dde3205a4f35cc68b11e7daaa017b3017168f769710eeb8b4e8fa6e2a41a9883',
    sizeBytes: 14551805,
    notes: 'New Monochrome Editorial UI (light & dark mode), updated typography, and visual polish.',
  },
};
