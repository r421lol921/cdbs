const url = "https://yttlrabgkfxbkieyrnfx.supabase.co/auth/v1/signup";
const key = "sb_publishable_EfF7wDmoYhkq53rsUGOCkg_GnDcZXDT";

fetch(url, {
  method: "POST",
  headers: {
    "apikey": key,
    "Content-Type": "application/json"
  },
  body: JSON.stringify({
    email: "test4@faundry.buzz",
    password: "password123",
    data: { username: "test4" }
  })
}).then(async r => {
  console.log("Status:", r.status);
  console.log("Body:", await r.text());
}).catch(console.error);
