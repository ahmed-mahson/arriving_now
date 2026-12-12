# ربط Supabase

المشروع: `fndyygmbwutomxxnbjly`  
اللوحة: https://supabase.com/dashboard/project/fndyygmbwutomxxnbjly  
المفتاح العام (publishable) مُضمّن في التطبيق في `android/app/src/main/java/com/arrivingnow/app/data/Supabase.kt`.

## ما الموجود الآن

- تسجيل ودخول حقيقي بالبريد وكلمة المرور عبر `Supabase Auth` (REST).
- نماذج قراءة للجداول في `SupabaseModels.kt`.
- مخطط قاعدة البيانات الكامل في `schema.sql` والهجرة `migrations/20261212120000_init.sql`.
- التطبيق يعمل أيضًا ببيانات محلية تجريبية إذا لم تكن الجداول منشورة بعد.

## ما الذي لا يمكن عمله بالمفتاح العام فقط؟

المفتاح `publishable` مخصص لواجهات التطبيق، ولا يسمح بتعديل بنية قاعدة البيانات أو إدارة المستخدمين من لوحة التحكم. لتنفيذ:

```bash
supabase link --project-ref fndyygmbwutomxxnbjly
supabase db push
```

تحتاج إلى:

1. تثبيت Supabase CLI.
2. تسجيل الدخول: `supabase login` أو متغير `SUPABASE_ACCESS_TOKEN`.
3. كلمة مرور قاعدة البيانات عند `supabase link` (أو `SUPABASE_DB_PASSWORD`).

هذه الأسرار غير متوفرة في المستودع، ولهذا لم تُنفّذ الهجرة بعد.

## خطوات التفعيل

1. من لوحة Supabase افتح **SQL Editor** وشغّل `schema.sql` (أو نفّذ الهجرة بعد الربط).
2. من **Authentication > Users** أنشئ حساب مدير النظام (هاتف `+967771421919` أو بريد)، ثم:
   ```sql
   update public.profiles
   set role = 'admin', approved = true, full_name = 'احمد محسون'
   where phone = '+967771421919';
   ```
3. فعّل **Email** (مفعّل حاليًا) و/أو **Phone** من Authentication > Providers. المصادقة بالهاتف تحتاج مزود SMS.
4. أضف البريد وكلمة المرور من التطبيق عبر شاشة «إنشاء حساب» ثم أكد البريد.

## حسابات التطبيق المحلية (تجريبي)

- الأدمن: `771421919` أو `احمد محسون` / كلمة المرور `734840710`.
- المتجر: `777123456` / `123456`.
- المندوب: `770555222` / `123456`.
- العميل: `777000111` / `123456`.

> في الإنتاج لا تُخزّن كلمات المرور محليًا؛ تُدار عبر Supabase Auth.
