/** 闪留学运营管理端 —— 通用资源控制台类型定义（schema 驱动，对接 API-001 /shlx/**） */

export interface ShlxOption {
  label: string;
  value: any;
}

export type ShlxFieldType =
  | 'date'
  | 'datetime'
  | 'json'
  | 'multiselect'
  | 'number'
  | 'password'
  | 'richtext'
  | 'select'
  | 'switch'
  | 'tags'
  | 'text'
  | 'textarea';

export interface ShlxField {
  /** 提交/回填字段名（lowerCamel，对齐 API-001） */
  key: string;
  label: string;
  type?: ShlxFieldType;
  options?: ShlxOption[];
  required?: boolean;
  placeholder?: string;
  help?: string;
  /** 栅格宽度（24 制），默认 12 */
  span?: number;
  /** 新增时的默认值 */
  default?: any;
  /** 编辑时禁用（如主键 / 编号） */
  editDisabled?: boolean;
  /** 仅新增时展示 */
  createOnly?: boolean;
  /** 仅编辑时展示 */
  editOnly?: boolean;
  /** 编辑时隐藏（不在 PUT 中提交） */
  hideOnEdit?: boolean;
  /** json 文本框行数 */
  rows?: number;
}

export interface ShlxColumn {
  dataIndex: string;
  title: string;
  width?: number;
  ellipsis?: boolean;
  /** 渲染提示：tag=状态标签，money=金额，datetime=时间，boolean=是/否，json=折叠 JSON */
  type?: 'boolean' | 'datetime' | 'json' | 'money' | 'tag' | 'text';
  /** 值 → 展示文案 */
  valueMap?: Record<string, string>;
  /** 值 → antd Tag 颜色 */
  colorMap?: Record<string, string>;
  /** 固定列 */
  fixed?: 'left' | 'right';
  /** 自定义展示（优先级高于 valueMap） */
  render?: (record: any) => string;
}

export interface ShlxFilter {
  key: string;
  placeholder?: string;
  label?: string;
  type?: 'date' | 'select' | 'text';
  options?: ShlxOption[];
  /** 实际查询参数名（默认同 key） */
  param?: string;
  width?: number;
}

export interface ShlxActionContext {
  record?: any;
  values?: Record<string, any>;
  get: (path: string, params?: Record<string, any>) => Promise<any>;
  post: (path: string, body?: Record<string, any>) => Promise<any>;
  put: (path: string, body?: Record<string, any>) => Promise<any>;
  del: (path: string) => Promise<any>;
  message: typeof import('ant-design-vue').message;
  reload: () => Promise<void>;
  /** 打开带表单字段的弹窗，提交时回调 onSubmit */
  openFields: (
    title: string,
    fields: ShlxField[],
    defaults: Record<string, any>,
    onSubmit: (values: Record<string, any>) => Promise<void>,
  ) => void;
  /** 路由跳转（如跳转对应运营页） */
  push: (path: string) => void;
}

export interface ShlxRowAction {
  key: string;
  label: string;
  danger?: boolean;
  primary?: boolean;
  /** 确认文案（填写后弹出二次确认） */
  confirm?: string;
  /** 仅当 visible 返回 true 时展示 */
  visible?: (record: any) => boolean;
  /** HTTP 方法，默认 POST */
  method?: 'DELETE' | 'POST' | 'PUT';
  /** 请求路径；字符串支持 {字段名} 占位（从 record 取值） */
  path?: string | ((record: any) => string);
  /** 请求体：函数 (record, values) => body；对象则与 values 合并；缺省用 values */
  body?: Record<string, any> | ((record: any, values: Record<string, any>) => any);
  /** 需要弹窗填写的字段（会渲染表单并校验必填） */
  fields?: ShlxField[];
  /** 弹窗提交时：把 values 作为 body（默认 true） */
  successMsg?: string;
  /** 自定义执行逻辑（优先于 path） */
  run?: (ctx: ShlxActionContext) => Promise<void>;
  /** 提交前从 record 预填表单字段 */
  prefill?: (record: any) => Record<string, any>;
}

export interface ShlxSubResource {
  key: string;
  label: string;
  kind?: 'list' | 'json' | 'object';
  /** list：列表 GET 路径；object/json：读取对象 GET 路径（可空） */
  path?: string | ((parent: any) => string);
  columns?: ShlxColumn[];
  rowKey?: string;
  /** 新增行 */
  add?: {
    label?: string;
    path?: string | ((parent: any) => string);
    fields: ShlxField[];
    defaults?: Record<string, any>;
  };
  /** 编辑行 */
  edit?: {
    fields: ShlxField[];
    path: (parent: any, row: any) => string;
  };
  /** 删除行 */
  remove?: {
    path: (parent: any, row: any) => string;
  };
  /** object/json 模式的保存路径（PUT），默认同 path */
  savePath?: string | ((parent: any) => string);
  /** object 模式：默认值（GET 不可用时） */
  defaultValue?: any;
  /** object 模式：把对象包装成提交体（如 rankings 需 { items: [...] }） */
  wrap?: (value: any) => any;
  /** object 模式提示 */
  hint?: string;
}

export interface ShlxObjectConfig {
  /** 表单字段；缺省时用 JSON 编辑器 */
  fields?: ShlxField[];
  /** items 模式：GET 返回 { items: [...] }，可编辑行后整体保存 */
  mode?: 'fields' | 'items';
  itemsKey?: string;
  rowKey?: string;
  itemColumns?: ShlxColumn[];
  itemFields?: ShlxField[];
  /** 保存路径，默认同 listPath */
  savePath?: string;
  hint?: string;
}

export interface ShlxResource {
  key: string;
  label: string;
  /** 列表（或对象）接口路径 */
  listPath: string;
  /** 行主键字段，默认 'id' */
  rowKey?: string;
  /** 是否分页，默认 true */
  paginated?: boolean;
  filters?: ShlxFilter[];
  columns?: ShlxColumn[];
  /** 详情接口；缺省 `${listPath}/${id}`；设为 false 禁用详情 */
  detailPath?: string | false | ((record: any) => string);
  detailLabel?: string;
  /** 新增配置 */
  create?: {
    path?: string;
    fields: ShlxField[];
    defaults?: Record<string, any>;
    label?: string;
    prefill?: () => Record<string, any>;
  };
  /** 编辑配置 */
  edit?: {
    path?: (record: any) => string;
    fields: ShlxField[];
  };
  /** 删除配置 */
  remove?: {
    path?: string | ((record: any) => string);
    confirm?: string;
  };
  /** 行操作 */
  actions?: ShlxRowAction[];
  /** 顶部工具栏操作（新增之外的导出/导入等） */
  toolbar?: ShlxRowAction[];
  /** 批量操作（配合行多选） */
  batch?: {
    actions: ShlxRowAction[];
    /** 批量 body 组装；缺省 { ids: [...] } */
    buildBody?: (keys: any[], values: Record<string, any>) => Record<string, any>;
  };
  /** 详情抽屉内的子资源 Tab */
  subResources?: ShlxSubResource[];
  /** 对象型配置（GET/PUT 单对象） */
  objectConfig?: ShlxObjectConfig;
  /** 说明文案 */
  note?: string;
  /** 自定义页面组件名（在 ResourcePanel 内特殊处理，如 homeConfig） */
  custom?: 'homeConfig';
}

export interface ShlxDomain {
  title: string;
  description: string;
  tabs: ShlxResource[];
}
