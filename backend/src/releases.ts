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
    versionCode: 4,
    versionName: '1.2.1',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.2.1/RUBINA-KITCHEN-Customer.apk',
    sha256: '9d8cbc14d693b5c39f0e4a65286ce6706fe0466a44b0891e494a27ad763f214f',
    sizeBytes: 16321161,
    notes: 'Fixed Add Address map, GPS accuracy checks, order tracking status/rider display, and address formatting.',
  },
  kitchen: {
    versionCode: 4,
    versionName: '1.2.1',
    apkUrl:
      'https://github.com/98iam/RUBINA-KITCHEN/releases/download/v1.2.1/RUBINA-KITCHEN-Partner.apk',
    sha256: '21a483a49ce0844b02b8b58397e3497ce54dac0ae04b0978a0d6f268c56efa0b',
    sizeBytes: 14551805,
    notes: 'Added GPS freshness/accuracy checks and confirmation dialog when setting the kitchen base location.',
  },
};
