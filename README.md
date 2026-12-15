# 基于SpringBoot+Vue的高校自习室预约管理系统的设计与实现

**项目编号** `A-213`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-213，基于SpringBoot+Vue的高校自习室预约管理系统的设计与实现」。具体材料以回复为准。

## 项目简介

高校自习室预约管理系统是一个面向管理者和使用者的多功能预约系统，旨在为学生和管理者提供更方便和有序的选择和管理服务，解决自习室的合理分配问题。

**技术架构**　前后端分离，前端使用 Vue3 + Element Plus，后端使用 Spring Boot + MyBatis，数据库使用 MySQL。

#### 适用角色

- **管理员（admin）**　系统最高权限，负责用户管理、系统管理、数据统计等。
- **用户/学生（user）**　使用自习室的主体，可以预约、签到、留言、投诉等。
- **工作人员（staff）**　管理自习室日常运营，处理预约、签到、投诉等。
- 新增角色（角色名称、角色编码、描述）。
- 分配菜单权限（弹出树形菜单勾选框）。
- 管理员可以在角色管理页面为每个角色分配菜单权限，分配后该角色用户重新登录即可看到更新后的菜单。

#### 核心功能

搜索用户（按用户名、姓名、状态等条件）。

**预约管理**

搜索预约记录（按用户、自习室、日期、状态等）。处理预约请求（审核通过/拒绝）。查看分配的自习室预约请求。

**数据统计（首页仪表盘）**

各自习室使用率排名（柱状图）。各时段预约热度（热力图/柱状图）。

**系统管理**

- **菜单管理**　增删改查系统菜单。
- **角色分配菜单**　为不同角色分配不同菜单权限。

用户注册（填写用户名、密码、姓名、手机号等）。

查看自习室详细信息（空闲时间、座位数、环境图片等）。

修改个人信息（姓名、联系方式等）。

管理自习室基本信息（座位数、开放时间等）。

- **展示列**　预约ID（关联reservation表） / 用户ID（关联sys_user表） / 签到时间 / 签退时间 / 状态（0-未签到 1-已签到 2-已签退 3-缺勤） / 创建时间。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

更新预约时，如果修改了座位或时间，同样需要进行冲突检测。此时需要排除当前预约自身的记录，避免自冲突。

普通用户访问预约列表、签到列表等接口时，后端强制将userId设置为当前登录用户的ID，确保用户只能查看自己的数据。

普通用户查询公告列表时，后端强制status=1，只返回已发布的公告，草稿和已撤回的公告对用户不可见。

系统支持图片文件上传（头像、自习室图片、轮播图等），使用UUID重命名避免文件名冲突，保存至配置的上传目录（D盘项目同名目录）。

#### 业务流程与规则

**菜单加载流程**

后端根据Session中的roleId查询该角色关联的所有菜单。将菜单组装为树形结构返回。前端根据菜单数据动态渲染侧边栏或顶部导航。

用户预约通过后，到达自习室可进行签到操作。系统自动记录签到时间。

学习结束后，用户进行签退操作，系统记录签退时间。

#### 系统设计

本系统的核心功能之一是确保同一座位在同一日期的同一时间段不会被重复预约。系统采用时间区间重叠检测算法：当新预约的开始时间小于已有预约的结束时间，且新预约的结束时间大于已有预约的开始时间时，判定为时间冲突。

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/01.jpg)
[![演示视频 00:15](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/02.jpg)

[![演示视频 01:04](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/03.jpg)
[![演示视频 01:19](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/04.jpg)

[![演示视频 01:24](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/05.jpg)
[![演示视频 01:52](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/06.jpg)

[![演示视频 02:26](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-213/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-213」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
