export interface ApiResult<T> {
  code: number;
  msg: string;
  data?: T;
}

export interface Tokens {
  accessToken: string;
  refreshToken?: string;
  accessExpiresAt?: string;
}

export interface UserInfo {
  userId: string;
  nickname?: string;
  avatarUrl?: string;
  identity?: string;
  studentCertStatus?: string;
  teacherCertStatus?: string;
  followerCount?: number;
  followingCount?: number;
  pointsBalance?: number;
  bio?: string;
  phoneMasked?: string;
  emailMasked?: string;
}

export interface UnreadInfo {
  total?: number;
  hasUnread?: boolean;
}

export interface LoginData {
  tokens?: Tokens;
  user?: UserInfo;
  needsIdentitySelection?: boolean;
}

export interface BootstrapData {
  loggedIn?: boolean;
  user?: UserInfo;
  unread?: UnreadInfo;
  minSupportedVersion?: string;
}

export interface AgreementItem {
  agreementVersionId?: string;
  agreementId?: string;
  id?: string;
  title?: string;
}

export interface PageData<T> {
  items?: T[];
  total?: number;
  nextCursor?: string;
  hasMore?: boolean;
}

export interface University {
  universityId: string;
  nameZh?: string;
  nameEn?: string;
  abbreviation?: string;
  country?: string;
  region?: string;
  worldRank?: number;
  worldRankSource?: string;
  worldRankYear?: string;
  intro?: string;
  history?: string;
  location?: string;
  examEnvironment?: string;
  acceptanceRate?: number | null;
  viewCount?: number;
  facultyCounts?: FacultyCounts;
  admission?: AdmissionMap;
}

export interface FacultyCounts {
  programCount?: number;
}

export interface AdmissionMap {
  BACHELOR?: AdmissionInfo;
  MASTER?: AdmissionInfo;
}

export interface AdmissionInfo {
  stage?: string;
  intro?: string;
  acceptanceRateMin?: string;
  acceptanceRateMax?: string;
  deadlineText?: string;
  termText?: string;
  totalCostMinUsd?: string;
  totalCostMaxUsd?: string;
  applicationFeeUsd?: string;
  tuitionMinUsd?: string;
  tuitionMaxUsd?: string;
  accommodationMinUsd?: string;
  accommodationMaxUsd?: string;
  livingMinUsd?: string;
  livingMaxUsd?: string;
  examRequirement?: string;
  materials?: string;
  process?: string;
  sourceNote?: string;
  dataUpdatedAt?: string;
}

export interface Major {
  majorId: string;
  nameZh?: string;
  nameEn?: string;
  category?: string;
  discipline?: string;
}

export interface Teacher {
  teacherId: string;
  name?: string;
  city?: string;
  verified?: boolean;
  tags?: string[];
  expertiseCountries?: string[];
  expertiseBusiness?: string[];
  followerCount?: number;
}

export interface Post {
  postId: string;
  title?: string;
  authorName?: string;
  likeCount?: number;
  commentCount?: number;
  favoriteCount?: number;
  contentStatus?: string;
  publishedAt?: string;
  topicTags?: string[];
  liked?: boolean;
  content?: string;
  summary?: string;
}

export interface CommentItem {
  authorName?: string;
  content?: string;
  body?: string;
  createdAt?: string;
  publishedAt?: string;
}

export interface MessageItem {
  messageId: string;
  type?: string;
  title?: string;
  subtitle?: string;
  body?: string;
  read?: boolean;
  createdAt?: string;
}

export interface CollectionItem {
  targetId?: string;
  universityId?: string;
  title?: string;
  targetTitle?: string;
  nameZh?: string;
  createdAt?: string;
}

export interface SchoolListItem {
  itemId?: string;
  universityId?: string;
  universityName?: string;
  nameZh?: string;
  title?: string;
  priority?: string;
  tier?: string;
  createdAt?: string;
}

export interface OrderItem {
  orderId?: string;
  orderNo?: string;
  status?: string;
  goodsPreview?: string;
  payable?: string;
  createdAt?: string;
}

export interface PointsInfo {
  balance?: number;
  available?: number;
  frozen?: number;
  consecutiveCheckinDays?: number;
  todayCheckedIn?: boolean;
}

export interface FeatureMap {
  rate_test?: boolean;
  teacher_booking?: boolean;
  ai_qa?: boolean;
  community?: boolean;
  other_test?: boolean;
  credit_conversion?: boolean;
}

export interface SummaryData {
  user?: UserInfo;
  unreadCount?: number;
  points?: PointsInfo;
  studentCertStatus?: string;
  features?: FeatureMap;
}

export interface TeacherOverview {
  teacherCertStatus?: string;
  profileCompleted?: boolean;
  pendingStudentCount?: number;
  offerCount?: number;
  canUseTeacherFeatures?: boolean;
  rejectReason?: string;
}

export interface StudentItem {
  appointmentId: string;
  studentName?: string;
  status?: string;
  submittedAt?: string;
  expectedConsultAt?: string;
  source?: string;
}
