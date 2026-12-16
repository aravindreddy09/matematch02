import { useEffect, useState, type FormEvent } from 'react'
import {
  Bell,
  Building2,
  ChevronDown,
  Heart,
  Home,
  MapPin,
  Menu,
  MessageCircle,
  Search,
  SlidersHorizontal,
  Sparkles,
  Users,
  X,
} from 'lucide-react'
import './App.css'

type Listing = {
  id: string | number
  title: string
  area: string
  rent: number
  distance?: string
  room?: string
  roomType?: string
  match: number
  image: string
  host: string
  hostImage: string
  tags?: string[]
  amenities?: string[]
  houseRules?: string[]
  imageUrl?: string
}

const fallbackListings: Listing[] = [
  {
    id: 1,
    title: 'Sunny room near the lake',
    area: 'Koramangala, Bengaluru',
    rent: 18000,
    distance: '3.2 km away',
    room: 'Private room',
    match: 94,
    image: 'https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=900&q=85',
    host: 'Rohan',
    hostImage: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=180&q=80',
    tags: ['Furnished', '2 BHK', 'Pet friendly'],
  },
  {
    id: 2,
    title: 'Calm apartment for creatives',
    area: 'Indiranagar, Bengaluru',
    rent: 22000,
    distance: '5.8 km away',
    room: 'Private room',
    match: 89,
    image: 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=900&q=85',
    host: 'Anika',
    hostImage: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=180&q=80',
    tags: ['Furnished', '3 BHK', 'No smoking'],
  },
  {
    id: 3,
    title: 'Modern flat with garden',
    area: 'HSR Layout, Bengaluru',
    rent: 16000,
    distance: '7.1 km away',
    room: 'Private room',
    match: 86,
    image: 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=900&q=85',
    host: 'Dev',
    hostImage: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=180&q=80',
    tags: ['Balcony', '2 BHK', 'Vegetarian'],
  },
]

const navItems = [
  { id: 'discover', label: 'Discover', icon: Home },
  { id: 'matches', label: 'Matches', icon: Sparkles, badge: 3 },
  { id: 'messages', label: 'Messages', icon: MessageCircle, badge: 2 },
  { id: 'listings', label: 'My listings', icon: Building2 },
]

function App() {
  const [activePage, setActivePage] = useState('discover')
  const [listings, setListings] = useState<Listing[]>(fallbackListings)
  const [liked, setLiked] = useState<(string | number)[]>([])
  const [interestSent, setInterestSent] = useState<(string | number)[]>([])
  const [menuOpen, setMenuOpen] = useState(false)
  const [search, setSearch] = useState('')
  const [filtersOpen, setFiltersOpen] = useState(false)
  const [profile, setProfile] = useState<any>(null)
  const [notifications, setNotifications] = useState<any[]>([])
  const [mineListings, setMineListings] = useState<any[]>([])
  const [listingModal, setListingModal] = useState(false)
  const [listingForm, setListingForm] = useState({
    title: '',
    area: '',
    rent: '',
    roomType: 'PRIVATE',
    moveInDate: '',
  })

  const apiUrl = import.meta.env.VITE_API_URL || 'http://127.0.0.1:8080'
  const demoAuth = `Basic ${btoa('priya@matematch.demo:Demo1234')}`

  useEffect(() => {
    fetch(`${apiUrl}/api/listings`)
      .then((response) => response.ok ? response.json() : Promise.reject())
      .then((items) => {
        if (Array.isArray(items)) {
          setListings(items.map((item: any) => ({
            ...item,
            room: item.roomType === 'SHARED' ? 'Shared room' : 'Private room',
            image: item.imageUrl || fallbackListings[0].image,
            host: item.ownerId ? 'MateMatch host' : 'Host',
            hostImage: fallbackListings[0].hostImage,
            tags: item.amenities?.length ? item.amenities : item.houseRules,
          })))
        }
      })
      .catch(() => setListings(fallbackListings))

    fetch(`${apiUrl}/api/profile`, { headers: { Authorization: demoAuth } })
      .then((response) => response.ok ? response.json() : null)
      .then((item) => item && setProfile(item))
      .catch(() => undefined)

    fetch(`${apiUrl}/api/notifications`, { headers: { Authorization: demoAuth } })
      .then((response) => response.ok ? response.json() : [])
      .then(setNotifications)
      .catch(() => setNotifications([]))

    fetch(`${apiUrl}/api/listings/mine`, { headers: { Authorization: demoAuth } })
      .then((response) => response.ok ? response.json() : [])
      .then(setMineListings)
      .catch(() => setMineListings([]))
  }, [])

  const toggleLike = (id: string | number) => {
    setLiked((current) =>
      current.includes(id) ? current.filter((item) => item !== id) : [...current, id],
    )
  }

  const sendInterest = async (id: string | number) => {
    const response = await fetch(`${apiUrl}/api/interests?listingId=${encodeURIComponent(String(id))}`, {
      method: 'POST',
      headers: { Authorization: demoAuth },
    })
    if (response.ok) {
      setInterestSent((current) => [...current, id])
    }
  }

  const createListing = async (event: FormEvent) => {
    event.preventDefault()
    const response = await fetch(`${apiUrl}/api/listings`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: demoAuth,
      },
      body: JSON.stringify({
        ...listingForm,
        rent: Number(listingForm.rent),
        deposit: Number(listingForm.rent),
        description: 'A comfortable and thoughtfully managed home.',
        amenities: ['Furnished', 'Wi-Fi'],
        houseRules: ['No smoking'],
      }),
    })
    if (response.ok) {
      const created = await response.json()
      setMineListings((current) => [created, ...current])
      setListingModal(false)
      setListingForm({ title: '', area: '', rent: '', roomType: 'PRIVATE', moveInDate: '' })
    }
  }

  const visibleListings = listings.filter((listing) =>
    `${listing.title} ${listing.area}`.toLowerCase().includes(search.toLowerCase()),
  )

  return (
    <div className="app-shell">
      <aside className={`sidebar ${menuOpen ? 'sidebar-open' : ''}`}>
        <div className="brand">
          <div className="brand-mark"><Users size={21} strokeWidth={2.5} /></div>
          <span>MateMatch</span>
        </div>

        <nav className="side-nav" aria-label="Main navigation">
          {navItems.map((item) => {
            const Icon = item.icon
            return (
              <button
                key={item.id}
                className={activePage === item.id ? 'nav-item active' : 'nav-item'}
                onClick={() => {
                  setActivePage(item.id)
                  setMenuOpen(false)
                }}
              >
                <Icon size={20} />
                <span>{item.label}</span>
                {item.badge && <b className="nav-badge">{item.badge}</b>}
              </button>
            )
          })}
        </nav>

        <div className="sidebar-bottom">
          <button className="profile-nav" onClick={() => setActivePage('profile')}>
            <img
              src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=160&q=80"
              alt="Priya Sharma"
            />
            <div>
              <strong>Priya Sharma</strong>
              <span>My profile</span>
            </div>
            <ChevronDown size={16} />
          </button>
        </div>
      </aside>

      {menuOpen && <button className="menu-backdrop" aria-label="Close menu" onClick={() => setMenuOpen(false)} />}

      <main className="main-content">
        <header className="topbar">
          <button className="mobile-menu" aria-label="Open menu" onClick={() => setMenuOpen(true)}>
            <Menu size={22} />
          </button>
          <div className="search-wrap">
            <Search size={19} />
            <input
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search area or neighbourhood"
              aria-label="Search listings"
            />
          </div>
          <div className="top-actions">
            <button className="icon-button notification-button" aria-label="Notifications">
              <Bell size={20} />
              {notifications.some((item) => !item.read) && <span />}
            </button>
            <button className="avatar-button" onClick={() => setActivePage('profile')} aria-label="Open profile">
              <img
                src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=160&q=80"
                alt=""
              />
            </button>
          </div>
        </header>

        {activePage === 'discover' && (
          <div className="page">
            <section className="page-heading">
              <div>
                <p className="eyebrow">Tuesday, 16 December</p>
                <h1>Find your next flatmate</h1>
                <p>Thoughtful matches for a place that feels right.</p>
              </div>
              <button className="filter-button" onClick={() => setFiltersOpen(!filtersOpen)}>
                <SlidersHorizontal size={18} />
                Filters
              </button>
            </section>

            {filtersOpen && (
              <section className="filter-panel">
                <label>
                  Location
                  <select defaultValue="Bengaluru">
                    <option>Bengaluru</option>
                    <option>Pune</option>
                    <option>Mumbai</option>
                  </select>
                </label>
                <label>
                  Budget
                  <select defaultValue="15000-25000">
                    <option value="15000-25000">₹15k – ₹25k</option>
                    <option value="10000-15000">₹10k – ₹15k</option>
                    <option value="25000-35000">₹25k – ₹35k</option>
                  </select>
                </label>
                <label>
                  Room type
                  <select defaultValue="Private">
                    <option>Private</option>
                    <option>Shared</option>
                    <option>Studio</option>
                  </select>
                </label>
                <button className="clear-button" onClick={() => setFiltersOpen(false)}>
                  <X size={16} /> Close
                </button>
              </section>
            )}

            <section className="recommendation-strip">
              <div className="recommendation-icon"><Sparkles size={20} /></div>
              <div>
                <strong>Great matches are waiting</strong>
                <span>Based on your location, budget and lifestyle preferences</span>
              </div>
              <button onClick={() => setActivePage('matches')}>View all matches</button>
            </section>

            <section className="listings-section">
              <div className="section-heading">
                <h2>Recommended for you</h2>
                <button onClick={() => setActivePage('matches')}>See all <span>→</span></button>
              </div>
              <div className="listing-grid">
                {visibleListings.map((listing) => (
                  <article className="listing-card" key={listing.id}>
                    <div className="listing-image-wrap">
                      <img src={listing.image} alt={listing.title} className="listing-image" />
                      <div className="match-badge"><Sparkles size={14} /> {listing.match}% match</div>
                      <button
                        className={liked.includes(listing.id) ? 'heart-button liked' : 'heart-button'}
                        aria-label="Save listing"
                        onClick={() => toggleLike(listing.id)}
                      >
                        <Heart size={18} fill={liked.includes(listing.id) ? 'currentColor' : 'none'} />
                      </button>
                    </div>
                    <div className="listing-body">
                      <div className="listing-main">
                        <h3>{listing.title}</h3>
                        <p><MapPin size={15} /> {listing.area}</p>
                      </div>
                      <div className="listing-meta">
                        <strong>₹{listing.rent.toLocaleString('en-IN')}<span>/month</span></strong>
                        <span>{listing.room}</span>
                      </div>
                      <div className="listing-tags">
                        {listing.tags?.map((tag) => <span key={tag}>{tag}</span>)}
                      </div>
                      <div className="listing-footer">
                        <div className="host">
                          <img src={listing.hostImage} alt="" />
                          <span>Hosted by <strong>{listing.host}</strong></span>
                        </div>
                        <button
                          className={interestSent.includes(listing.id) ? 'interest-button sent' : 'interest-button'}
                          onClick={() => sendInterest(listing.id)}
                        >
                          {interestSent.includes(listing.id) ? 'Interest sent' : 'Send interest'}
                        </button>
                      </div>
                    </div>
                  </article>
                ))}
              </div>
              {visibleListings.length === 0 && (
                <div className="empty-state">
                  <Search size={28} />
                  <h3>No listings found</h3>
                  <p>Try another neighbourhood or clear your search.</p>
                </div>
              )}
            </section>
          </div>
        )}

        {activePage === 'matches' && (
          <div className="page">
            <section className="page-heading">
              <div>
                <p className="eyebrow">Compatibility insights</p>
                <h1>Your best matches</h1>
                <p>People and listings ranked by your preferences.</p>
              </div>
            </section>
            <div className="match-cards">
              {listings.map((listing) => (
                <article className="match-card" key={listing.id}>
                  <img src={listing.image} alt="" />
                  <div>
                    <span className="match-score">{listing.match}% compatible</span>
                    <h3>{listing.title}</h3>
                    <p><MapPin size={15} /> {listing.area}</p>
                    <div className="match-factors">
                      <span>Budget</span><span>Location</span><span>Lifestyle</span>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          </div>
        )}

        {activePage === 'messages' && (
          <div className="page">
            <section className="page-heading"><div><p className="eyebrow">Inbox</p><h1>Messages</h1></div></section>
            <div className="message-state">
              <MessageCircle size={36} />
              <h2>No conversations yet</h2>
              <p>Send an interest request to start a conversation.</p>
              <button onClick={() => setActivePage('discover')}>Discover listings</button>
            </div>
          </div>
        )}

        {activePage === 'listings' && (
          <div className="page">
            <section className="page-heading">
              <div><p className="eyebrow">Manage</p><h1>My listings</h1></div>
              <button className="primary-button" onClick={() => setListingModal(true)}>+ Add listing</button>
            </section>
            {mineListings.length === 0 ? (
              <div className="message-state">
                <Building2 size={36} />
                <h2>You have no active listings</h2>
                <p>Create a room or roommate listing to find the right people.</p>
              </div>
            ) : (
              <div className="listing-grid">
                {mineListings.map((listing) => (
                  <article className="listing-card" key={listing.id}>
                    <div className="listing-body">
                      <h3>{listing.title}</h3>
                      <p><MapPin size={15} /> {listing.area}</p>
                      <strong>₹{listing.rent?.toLocaleString('en-IN')}/month</strong>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </div>
        )}

        {activePage === 'profile' && (
          <div className="page">
            <section className="page-heading"><div><p className="eyebrow">Account</p><h1>My profile</h1></div></section>
            <article className="profile-card">
              <img
                src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=85"
                alt={profile?.displayName || 'Priya Sharma'}
              />
              <div>
                <h2>{profile?.displayName || 'Priya Sharma'}</h2>
                <p>{profile?.occupation || 'Product designer'} · {profile?.area || 'Bengaluru'}</p>
                <div className="profile-facts">
                  <span>Budget: ₹{(profile?.monthlyBudget || 22000).toLocaleString('en-IN')}</span>
                  <span>Move-in: {profile?.moveInDate ? new Date(profile.moveInDate).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : 'Jan 2027'}</span>
                  <span>{profile?.cleanliness || 'Tidy'} · {profile?.sleepSchedule || 'Normal'} · {profile?.foodPreference || 'No preference'}</span>
                </div>
                <button
                  className="primary-button"
                  onClick={async () => {
                    if (!profile) return
                    const area = window.prompt('Preferred area', profile.area || 'Bengaluru')
                    const budget = window.prompt('Monthly budget', String(profile.monthlyBudget || 22000))
                    if (area === null || budget === null) return
                    const response = await fetch(`${apiUrl}/api/profile`, {
                      method: 'PUT',
                      headers: { 'Content-Type': 'application/json', Authorization: demoAuth },
                      body: JSON.stringify({ ...profile, area, monthlyBudget: Number(budget) }),
                    })
                    if (response.ok) setProfile(await response.json())
                  }}
                >
                  Edit profile
                </button>
              </div>
            </article>
          </div>
        )}
      </main>
      {listingModal && (
        <div className="modal-backdrop" role="presentation" onMouseDown={() => setListingModal(false)}>
          <form className="listing-modal" onSubmit={createListing} onMouseDown={(event) => event.stopPropagation()}>
            <div className="modal-heading">
              <div>
                <p className="eyebrow">New listing</p>
                <h2>Create a room listing</h2>
              </div>
              <button type="button" aria-label="Close" onClick={() => setListingModal(false)}><X size={20} /></button>
            </div>
            <label>Title<input required value={listingForm.title} onChange={(event) => setListingForm({ ...listingForm, title: event.target.value })} placeholder="Sunny private room" /></label>
            <label>Area<input required value={listingForm.area} onChange={(event) => setListingForm({ ...listingForm, area: event.target.value })} placeholder="Koramangala" /></label>
            <div className="modal-row">
              <label>Monthly rent<input required min="1" type="number" value={listingForm.rent} onChange={(event) => setListingForm({ ...listingForm, rent: event.target.value })} placeholder="18000" /></label>
              <label>Room type<select value={listingForm.roomType} onChange={(event) => setListingForm({ ...listingForm, roomType: event.target.value })}><option value="PRIVATE">Private</option><option value="SHARED">Shared</option></select></label>
            </div>
            <label>Move-in date<input type="date" value={listingForm.moveInDate} onChange={(event) => setListingForm({ ...listingForm, moveInDate: event.target.value })} /></label>
            <button className="primary-button modal-submit" type="submit">Publish listing</button>
          </form>
        </div>
      )}
    </div>
  )
}

export default App
