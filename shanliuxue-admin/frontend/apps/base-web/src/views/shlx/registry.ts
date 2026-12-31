import { communityDomain } from './configs/community';
import { contentDomain } from './configs/content';
import { platformDomain } from './configs/platform';
import { systemDomain } from './configs/system';
import { tradeDomain } from './configs/trade';
import { usersDomain } from './configs/users';
import type { ShlxDomain } from './types';

/** 六大运营域（侧边栏入口与域页面一一对应，无重复入口） */
export const SHLX_DOMAINS: Record<string, ShlxDomain> = {
  community: communityDomain,
  content: contentDomain,
  platform: platformDomain,
  system: systemDomain,
  trade: tradeDomain,
  users: usersDomain,
};

export function getDomain(key: string): ShlxDomain | undefined {
  return SHLX_DOMAINS[key];
}
