export function countryName(code: string): string {
  const map: Record<string, string> = {
    'AU': '澳大利亚', 'US': '美国', 'GB': '英国', 'UK': '英国', 'HK': '中国香港',
    'CA': '加拿大', 'SG': '新加坡', 'NZ': '新西兰', 'JP': '日本', 'MY': '马来西亚'
  };
  const name = map[code];
  return name !== undefined ? name : (code.length === 0 ? '海外' : code);
}

export function identityName(code: string): string {
  const map: Record<string, string> = {
    'HIGH_SCHOOL': '高中生', 'UNDERGRADUATE': '大学生', 'OVERSEAS_STUDENT': '留学生',
    'EMPLOYED': '在职人员', 'OTHER': '其他', 'EDUCATOR': '教育从业者'
  };
  const name = map[code];
  return name !== undefined ? name : code;
}

export function statusName(code: string): string {
  const map: Record<string, string> = {
    'APPROVED': '已通过', 'PENDING': '审核中', 'REJECTED': '已驳回', 'NONE': '未认证',
    'PUBLISHED': '已发布', 'COMPLETED': '已完成', 'PENDING_CONFIRM': '待确认',
    'ACCEPTED': '已接受', 'CANCELLED': '已取消'
  };
  const name = map[code];
  return name !== undefined ? name : code;
}

export function dateShort(raw: string): string {
  return raw.length >= 10 ? raw.substring(0, 10) : raw;
}

export function joinStrings(items: string[] | undefined, sep: string): string {
  if (items === undefined || items.length === 0) {
    return '—';
  }
  return items.join(sep);
}
