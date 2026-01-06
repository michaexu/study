// 学段列表
export const EDUCATION_LEVELS = ['小学', '初中', '高中'];

// 年级列表（所有年级）
export const GRADES = ['一年级', '二年级', '三年级', '四年级', '五年级', '六年级'];

// 学段到年级的映射关系
export const EDUCATION_LEVEL_GRADES = {
  '小学': ['一年级', '二年级', '三年级', '四年级', '五年级', '六年级'],
  '初中': ['七年级', '八年级', '九年级'],
  '高中': ['高一', '高二', '高三']
};

// 根据学段获取对应的年级列表
export const getGradesByEducationLevel = (educationLevel) => {
  console.log('[getGradesByEducationLevel] 输入参数:', educationLevel);
  console.log('[getGradesByEducationLevel] 映射关系:', EDUCATION_LEVEL_GRADES);
  const result = EDUCATION_LEVEL_GRADES[educationLevel] || GRADES;
  console.log('[getGradesByEducationLevel] 返回结果:', result);
  return result;
};

// 科目列表
export const SUBJECTS = ['语文', '数学', '英语', '科学', '美术', '音乐', '体育', '手抄报'];

// 版本列表
export const VERSIONS = ['人教版', '北师大版', '苏教版', '通用版'];

// 资源类型列表
export const TYPES = ['试卷', '课件', '电子书', '手抄报', '笔记'];

// 管理员愿望阈值
export const ADMIN_WISH_THRESHOLD = 50;

// 模拟资源数据
export const MOCK_RESOURCES = [
  {
    id: '1',
    title: '2024秋季三年级数学期中模拟卷',
    description: '含详细答案解析，覆盖第一至第四单元重点内容。',
    grade: '三年级',
    subject: '数学',
    version: '人教版',
    type: '试卷',
    fileSize: '1.2MB',
    uploader: '张老师',
    uploadDate: '2024-10-15',
    previewUrl: 'https://picsum.photos/seed/math1/800/1000',
    downloadCount: 1250,
    pointsRequired: 5,
    tags: ['期中', '精品', '解析']
  },
  {
    id: '2',
    title: '四年级英语上册核心单词背诵手册',
    description: '整理了全册重点单词与常用短语，带音标和例句。',
    grade: '四年级',
    subject: '英语',
    version: '人教版',
    type: '笔记',
    fileSize: '3.5MB',
    uploader: '英语达人',
    uploadDate: '2024-09-20',
    previewUrl: 'https://picsum.photos/seed/eng1/800/1000',
    downloadCount: 3400,
    pointsRequired: 0,
    tags: ['背诵', '核心', '免费']
  },
  {
    id: '3',
    title: '垃圾分类手抄报模板（高清版）',
    description: '精美手绘边框，适合环保主题作业。',
    grade: '一年级',
    subject: '手抄报',
    version: '通用版',
    type: '手抄报',
    fileSize: '8.2MB',
    uploader: '画画的小明',
    uploadDate: '2024-11-01',
    previewUrl: 'https://picsum.photos/seed/paint1/800/1000',
    downloadCount: 890,
    pointsRequired: 10,
    tags: ['环保', '创意', '模板']
  },
  {
    id: '4',
    title: '五年级语文上册古诗词背诵卡',
    description: '精选古诗词，配有注释和译文。',
    grade: '五年级',
    subject: '语文',
    version: '人教版',
    type: '笔记',
    fileSize: '2.1MB',
    uploader: '语文老师',
    uploadDate: '2024-10-20',
    previewUrl: 'https://picsum.photos/seed/chinese1/800/1000',
    downloadCount: 2100,
    pointsRequired: 3,
    tags: ['古诗词', '背诵', '注释']
  },
  {
    id: '5',
    title: '六年级科学实验报告模板',
    description: '标准实验报告格式，适合科学课作业。',
    grade: '六年级',
    subject: '科学',
    version: '通用版',
    type: '笔记',
    fileSize: '1.8MB',
    uploader: '科学达人',
    uploadDate: '2024-11-05',
    previewUrl: 'https://picsum.photos/seed/science1/800/1000',
    downloadCount: 1560,
    pointsRequired: 8,
    tags: ['实验', '模板', '科学']
  },
  {
    id: '6',
    title: '二年级数学口算练习册',
    description: '每日一练，提升口算能力。',
    grade: '二年级',
    subject: '数学',
    version: '人教版',
    type: '试卷',
    fileSize: '0.9MB',
    uploader: '数学老师',
    uploadDate: '2024-10-25',
    previewUrl: 'https://picsum.photos/seed/math2/800/1000',
    downloadCount: 3200,
    pointsRequired: 0,
    tags: ['口算', '练习', '免费']
  }
];

// 模拟愿望数据
export const MOCK_WISHES = [
  {
    id: 'w1',
    title: '急求人教版五年级上册数学奥数拓展题',
    description: '孩子准备参加竞赛，希望能有一些难度较高的配套练习。',
    requester: '家长_小张',
    grade: '五年级',
    subject: '数学',
    likes: 48,
    targetLikes: 50,

    createdAt: '2024-11-10',
    status: 'active'
  },
  {
    id: 'w2',
    title: '想要最新的垃圾分类英文手抄报素材',
    description: '学校这周的主题活动，需要中英文对照的简洁素材。',
    requester: 'Lily妈',
    grade: '三年级',
    subject: '手抄报',
    likes: 15,
    targetLikes: 50,

    createdAt: '2024-11-12',
    status: 'active'
  },
  {
    id: 'w3',
    title: '求北师大版六年级下册全册课件PPT',
    description: '刚接手的班级，希望能参考一下优秀的教学设计。',
    requester: '王老师',
    grade: '六年级',
    subject: '数学',
    likes: 55,
    targetLikes: 50,

    createdAt: '2024-11-05',
    status: 'met'
  }
];

