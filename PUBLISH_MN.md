# GitHub-д нийтлэх (эзэмшигч хийх)
Энэ ZIP нь БД2-ийн тусдаа сэргээн хэрэгжүүлсэн хувилбар. Өмнөх commit түүхийг устгахгүй, force push хийхгүй.
1. ZIP-ийг задлаад Terminal нээ. Эх репог тусдаа хавтас руу тат: `git clone https://github.com/maralgoo-gan/BD1-9.git`.
2. `cd BD1-9`; `git switch -c bd2-final`. ZIP доторх src/, tests/, docs/, examples/, README.md, CHANGELOG.md, .gitignore, run.sh, test.sh, run.bat файлуудыг хуул. `git diff` болон `git status`-аар өөрчлөлт, хуучин тест/API нийцлийг шалга. Хуучин үлдсэн тестүүд шинэ API-тай нийцэх эсэхийг шийдэж байж үргэлжлүүл.
3. `git rm --cached --ignore-unmatch .DS_Store`; `bash test.sh`; үр дүнг шалга. Хуучин draft баримтыг хэрэгтэй бол архивла.
4. `git add .`; `git commit -m "Finalize BD2 after peer review"`; `git push -u origin bd2-final`. GitHub дээр PR нээж багийнхан review хийнэ; main-д merge хийнэ.
5. `git switch main`; `git pull`; `git tag -a v2.0.0 -m "BD2 Final"`; `git push origin v2.0.0`. Хэрэв tag аль хэдийн байгаа бол хүчээр солихгүй, багтай тохирч шинэ tag болон баримт/QR-аа шинэчил.
6. GitHub Releases → Draft a new release → v2.0.0 → Publish. Final Report, Manual, Poster хавсарга. Постерийн QR-г шалга. Тайланд бодит commit, гишүүн бүрийн оролцоог багийнхан нягтлан бичнэ.
