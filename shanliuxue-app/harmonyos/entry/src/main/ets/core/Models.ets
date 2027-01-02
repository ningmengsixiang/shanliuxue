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


// ---- 全量业务模块（对齐 H5 / Android 二级页面） ----
export interface BoardItem { boardId: string; name?: string; institutionName?: string; year?: number; universityCount?: number; }
export interface CaseItem { caseId: string; title?: string; authorName?: string; likeCount?: number; tags?: string[]; }
export interface LectureItem { lectureId: string; title?: string; durationSeconds?: number; viewCount?: number; }
export interface CreditProjectItem { projectId: string; name?: string; universityName?: string; country?: string; }
export interface ServicePlanItem { planId: string; name?: string; priceRange?: string; audience?: string; services?: string[]; }
export interface OtherTestItem { testId: string; name?: string; description?: string; enabled?: boolean; }
export interface GoodsItem { goodsId: string; name?: string; pointsPrice?: number; exchangedCount?: number; }
export interface MallHomeData { popularGoods?: GoodsItem[]; }
export interface PointsData { balance?: number; available?: number; frozen?: number; consecutiveCheckinDays?: number; todayCheckedIn?: boolean; }
export interface BankAccount { accountName?: string; bankName?: string; accountNoMasked?: string; currency?: string; note?: string; }
export interface RemittanceData { enabled?: boolean; account?: BankAccount; instructions?: string; }
export interface AiHomeData { quotaRemaining?: number; quotaTotal?: number; quickPrompts?: string[]; }
export interface AiSessionItem { sessionId: string; title?: string; }
export interface AiMessageItem { role?: string; content?: string; }
export interface AiSendData { quotaRemaining?: number; messages?: AiMessageItem[]; }
export interface TranslationItem { translationId?: string; sourceText?: string; translatedText?: string; }
export interface TopicHotItem { title?: string; topicId?: string; heat?: string; }
export interface HotData { hotSpots?: TopicHotItem[]; }
export interface AppointmentItem { appointmentId?: string; teacherName?: string; status?: string; expectedConsultAt?: string; rejectReason?: string; }
export interface RateHotUniversity { universityId: string; universityName?: string; nameZh?: string; sort?: number; }
export interface RateEntryData { participantCount?: number; tickerItems?: string[]; hotUniversities?: RateHotUniversity[]; }
