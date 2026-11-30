# 推送到 GitHub（账号 xiaohada）

本机未安装 `gh`，用网页建仓 + git 命令即可。

## 1. 网页建空仓

1. 打开 https://github.com/new  
2. Owner: **xiaohada**  
3. Repository name: **grantops-ledger**  
4. Public  
5. **不要**勾选 README / .gitignore / license（本地已有）  
6. Create repository  

## 2. 本地首次推送

在 PowerShell：

```powershell
cd D:\tuoda\grantops-ledger

git branch -M main
git remote add origin https://github.com/xiaohada/grantops-ledger.git
git push -u origin main
```

若用 SSH：

```powershell
git remote add origin git@github.com:xiaohada/grantops-ledger.git
git push -u origin main
```

浏览器登录弹窗或 Personal Access Token 即可。

## 3. 可选：安装 GitHub CLI（以后一键建仓）

https://cli.github.com/ → 安装后：

```powershell
gh auth login
gh repo create xiaohada/grantops-ledger --public --source=. --remote=origin --push
```

## 4. 推完后 README 对外一句话

> JDK 17 + Spring Boot 2.7.18 grant ledger. Controller/Manager/DAO, bind-on-save, XsqlBuilder. Sample: GfRound CRUD + H2 + Vue 3.
